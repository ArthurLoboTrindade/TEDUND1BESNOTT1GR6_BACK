package br.ucsal.scmaf.ponto.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.core.UsuarioLogado;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.service.BaseService;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.StatusDisponibilidade;
import br.ucsal.scmaf.ponto.domain.TipoPonto;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoUsoRepository;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoInstalacaoRepository;

/**
 * Regras do ponto que precisam do banco. As que nao precisam moram na entidade
 * (RN06, RN09, RN11, RN13, RN16, RF36).
 *
 * RN17: so o fiscal da UC do ponto cadastra, edita, inativa, reativa e exclui.
 * A leitura e livre para quem nao e fiscal (o USUARIO escolhe o ponto da solicitacao);
 * para o fiscal, a lista e a consulta ficam restritas a UC dele.
 */
@Service
public class PontoService extends BaseService<PontoMonitoramento> {

    private final PontoRepository pontos;
    private final FiscalRepository fiscais;
    private final UsuarioLogado usuarioLogado;
    private final SolicitacaoUsoRepository solicitacoes;
    private final SolicitacaoInstalacaoRepository instalacoes;

    public PontoService(PontoRepository pontos, FiscalRepository fiscais, UsuarioLogado usuarioLogado,
            SolicitacaoUsoRepository solicitacoes, SolicitacaoInstalacaoRepository instalacoes) {
        super(pontos, "Ponto de monitoramento");
        this.pontos = pontos;
        this.fiscais = fiscais;
        this.usuarioLogado = usuarioLogado;
        this.solicitacoes = solicitacoes;
        this.instalacoes = instalacoes;
    }

    /** RN17 (leitura): para o fiscal, ponto de outra UC responde 404. As listas e a UC sao carregadas aqui. */
    @Override
    @Transactional(readOnly = true)
    public PontoMonitoramento buscarPorId(Long id) {
        PontoMonitoramento ponto = super.buscarPorId(id);
        Optional<Long> ucDoFiscal = ucDoFiscalLogado();
        if (ucDoFiscal.isPresent() && !ucDoFiscal.get().equals(ponto.getUnidadeConservacaoId())) {
            throw new RecursoNaoEncontradoException("Ponto de monitoramento", id);
        }
        carregarDependencias(ponto);
        return ponto;
    }

    /** RN17 (leitura): para o fiscal, a lista vem sempre filtrada pela UC dele. */
    @Override
    @Transactional(readOnly = true)
    public Page<PontoMonitoramento> listar(Map<String, String> filtro, Pageable pageable) {
        Map<String, String> criterios = new HashMap<>(filtro);
        ucDoFiscalLogado().ifPresent(uc -> criterios.put("unidadeConservacaoId", String.valueOf(uc)));
        Page<PontoMonitoramento> pagina = super.listar(criterios, pageable);
        pagina.forEach(PontoService::carregarDependencias);
        return pagina;
    }

    /** RN06 + RN17: o ponto novo recebe a UC do fiscal logado. RN20: UC inativa nao recebe ponto. */
    @Override
    protected void antesDeCriar(PontoMonitoramento ponto) {
        Fiscal fiscal = usuarioLogado.id()
                .flatMap(fiscais::findByUsuarioId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Somente um fiscal vinculado a uma UC pode cadastrar pontos (RN17)."));
        UnidadeConservacao uc = fiscal.getUnidadeConservacao();
        if (!uc.estaAtiva()) {
            throw new RegraNegocioException("A UC do fiscal esta inativa e nao pode receber novos pontos (RN20).");
        }
        ponto.vincularUnidade(uc);
    }

    /** RN17 (escrita): editar, inativar, reativar e excluir so pelo fiscal da UC do ponto. */
    private void exigirFiscalDoPonto(PontoMonitoramento ponto) {
        Long uc = ucDoFiscalLogado().orElseThrow(() -> new RegraNegocioException(
                "Somente um fiscal vinculado a uma UC pode gerenciar pontos (RN17)."));
        if (!uc.equals(ponto.getUnidadeConservacaoId())) {
            throw new RecursoNaoEncontradoException("Ponto de monitoramento", ponto.getId());
        }
    }

    /** RN07 / RF37: ponto com solicitacoes (historico) nao pode ser excluido; o caminho e inativar. */
    @Override
    public void excluir(Long id) {
        PontoMonitoramento ponto = buscarPorId(id);
        exigirFiscalDoPonto(ponto);
        if (solicitacoes.existsByPontoId(id) || instalacoes.existsByPontoId(id)) {
            throw new RegraNegocioException(
                    "O ponto possui solicitacoes vinculadas e nao pode ser excluido. Utilize a inativacao (RN07).");
        }
        super.excluir(id);
    }

    /** RN17 + QA-13: ponto com reserva aprovada de hoje em diante nao pode ser inativado. */
    @Override
    protected void aoInativar(PontoMonitoramento ponto, String motivo, String descricao) {
        exigirFiscalDoPonto(ponto);
        if (solicitacoes.existsByPontoIdAndStatusAndDataUsoGreaterThanEqual(
                ponto.getId(), StatusSolicitacao.APROVADA, LocalDate.now())) {
            throw new RegraNegocioException(
                    "O ponto tem reservas aprovadas a partir de hoje e nao pode ser inativado agora (QA-13).");
        }
        super.aoInativar(ponto, motivo, descricao);
    }

    /** RN17. */
    @Override
    protected void aoReativar(PontoMonitoramento ponto) {
        exigirFiscalDoPonto(ponto);
        super.aoReativar(ponto);
    }

    private Optional<Long> ucDoFiscalLogado() {
        return usuarioLogado.id()
                .flatMap(fiscais::findByUsuarioId)
                .map(Fiscal::getUnidadeConservacaoId);
    }

    /** Os getters devolvem copias (List.copyOf), e copiar percorre a lista: isso a carrega do banco. */
    private static void carregarDependencias(PontoMonitoramento ponto) {
        ponto.getEquipamentos();
        ponto.getSoftwares().forEach(software -> software.getEspeciesAtividades());
        if (ponto.getUnidadeConservacao() != null) {
            ponto.getUnidadeConservacao().getSigla();
        }
    }

    /** RN17 na edicao + RN21: sigla unica (na edicao, a propria sigla do ponto nao conta como repetida). */
    @Override
    protected void validar(PontoMonitoramento entidade, PontoMonitoramento existente) {
        if (existente != null) {
            exigirFiscalDoPonto(existente);
        }
        String sigla = entidade.getSigla();
        boolean repetida = existente == null
                ? pontos.existsBySiglaIgnoreCase(sigla)
                : pontos.existsBySiglaIgnoreCaseAndIdNot(sigla, existente.getId());
        if (repetida) {
            throw new RegraNegocioException("Ja existe um ponto com a sigla " + sigla + ".", "SIGLA_REPETIDA");
        }
    }

    /** RF35: a edicao passa pelas mesmas regras do cadastro (RN16). A UC do ponto nao muda na edicao. */
    @Override
    protected void copiarDados(PontoMonitoramento origem, PontoMonitoramento destino) {
        destino.atualizarDados(origem.getSigla(), origem.getNome(), origem.getTipo(), origem.getDescricao(),
                origem.getCapacidade(), origem.getCoordenadas(), origem.getEquipamentos(), origem.getSoftwares());
    }

    /** RF38: filtros por tipo, disponibilidade, UC, sigla e nome, alem do status da base. */
    @Override
    protected Specification<PontoMonitoramento> especificacao(Map<String, String> filtro) {
        Specification<PontoMonitoramento> spec = super.especificacao(filtro);

        String tipo = filtro.get("tipo");
        if (tipo != null) {
            TipoPonto valor = converter(TipoPonto.class, tipo, "Tipo de ponto");
            spec = spec.and((root, query, cb) -> cb.equal(root.get("tipo"), valor));
        }
        String disponibilidade = filtro.get("disponibilidade");
        if (disponibilidade != null) {
            StatusDisponibilidade valor = converter(StatusDisponibilidade.class, disponibilidade, "Disponibilidade");
            spec = spec.and((root, query, cb) -> cb.equal(root.get("disponibilidade"), valor));
        }
        String uc = filtro.get("unidadeConservacaoId");
        if (uc != null) {
            Long ucId;
            try {
                ucId = Long.valueOf(uc.trim());
            } catch (NumberFormatException e) {
                throw new RegraNegocioException("unidadeConservacaoId invalido: " + uc);
            }
            spec = spec.and((root, query, cb) -> cb.equal(root.get("unidadeConservacao").get("id"), ucId));
        }
        String nome = filtro.get("nome");
        if (nome != null) {
            String padrao = "%" + nome.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), padrao));
        }
        String sigla = filtro.get("sigla");
        if (sigla != null) {
            String padrao = "%" + sigla.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("sigla")), padrao));
        }
        return spec;
    }

    private static <E extends Enum<E>> E converter(Class<E> tipo, String valor, String campo) {
        try {
            return Enum.valueOf(tipo, valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException(campo + " invalido(a): " + valor);
        }
    }
}