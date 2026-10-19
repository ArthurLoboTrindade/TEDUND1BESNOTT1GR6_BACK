package br.ucsal.scmaf.ponto.service;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.service.BaseService;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.StatusDisponibilidade;
import br.ucsal.scmaf.ponto.domain.TipoPonto;
import br.ucsal.scmaf.ponto.repository.PontoRepository;

/**
 * Regras do ponto que precisam do banco. As que nao precisam moram na entidade
 * (RN09, RN11, RN13, RN16, RF36).
 *
 * PENDENTE (quando a UC existir): RN20 (UC inativa nao recebe ponto) e filtro por ucId.
 */
@Service
public class PontoService extends BaseService<PontoMonitoramento> {

    private final PontoRepository pontos;

    public PontoService(PontoRepository pontos) {
        super(pontos, "Ponto de monitoramento");
        this.pontos = pontos;
    }

    /**
     * As listas do ponto (equipamentos, softwares e especies) sao carregadas "sob demanda" (LAZY).
     * Com open-in-view desligado, o controller monta o JSON DEPOIS que a transacao fechou;
     * por isso as listas sao carregadas aqui, ainda dentro da transacao.
     */
    @Override
    @Transactional(readOnly = true)
    public PontoMonitoramento buscarPorId(Long id) {
        PontoMonitoramento ponto = super.buscarPorId(id);
        carregarListas(ponto);
        return ponto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PontoMonitoramento> listar(Map<String, String> filtro, Pageable pageable) {
        Page<PontoMonitoramento> pagina = super.listar(filtro, pageable);
        pagina.forEach(PontoService::carregarListas);
        return pagina;
    }

    /** Os getters devolvem copias (List.copyOf), e copiar percorre a lista: isso a carrega do banco. */
    private static void carregarListas(PontoMonitoramento ponto) {
        ponto.getEquipamentos();
        ponto.getSoftwares().forEach(software -> software.getEspeciesAtividades());
    }

    /** RN21: sigla unica. Na edicao, a propria sigla do ponto nao conta como repetida. */
    @Override
    protected void validar(PontoMonitoramento entidade, PontoMonitoramento existente) {
        String sigla = entidade.getSigla();
        boolean repetida = existente == null
                ? pontos.existsBySiglaIgnoreCase(sigla)
                : pontos.existsBySiglaIgnoreCaseAndIdNot(sigla, existente.getId());
        if (repetida) {
            throw new RegraNegocioException("Ja existe um ponto com a sigla " + sigla + ".", "SIGLA_REPETIDA");
        }
    }

    /** RF35: a edicao passa pelas mesmas regras do cadastro (RN16 dentro de atualizarDados). */
    @Override
    protected void copiarDados(PontoMonitoramento origem, PontoMonitoramento destino) {
        destino.atualizarDados(origem.getSigla(), origem.getNome(), origem.getTipo(), origem.getDescricao(),
                origem.getCapacidade(), origem.getCoordenadas(), origem.getEquipamentos(), origem.getSoftwares());
    }

    /** RF38: filtros por tipo e disponibilidade, alem do status da base e da sigla/nome por trecho. */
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