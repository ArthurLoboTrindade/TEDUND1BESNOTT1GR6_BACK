package br.ucsal.scmaf.solicitacao.service;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.DadosSoftware;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoInstalacaoRequestDTO;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoInstalacaoResponseDTO;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoInstalacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class SolicitacaoInstalacaoService {

    private final SolicitacaoInstalacaoRepository solicitacoes;
    private final PontoRepository pontos;
    private final UsuarioRepository usuarios;
    private final AuditoriaService auditoria;
    private final FiscalRepository fiscais;

    public SolicitacaoInstalacaoService(SolicitacaoInstalacaoRepository solicitacoes, PontoRepository pontos,
                                        UsuarioRepository usuarios, AuditoriaService auditoria,
                                        FiscalRepository fiscais) {
        this.solicitacoes = solicitacoes;
        this.pontos = pontos;
        this.usuarios = usuarios;
        this.auditoria = auditoria;
        this.fiscais = fiscais;
    }

    /** RF52: solicitante e data vem do servidor (RN22); ponto inativo e recusado na entidade (RN20). */
    @Transactional
    public SolicitacaoInstalacaoResponseDTO criar(SolicitacaoInstalacaoRequestDTO dto, Long usuarioId) {
        Usuario solicitante = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario", usuarioId));
        SolicitacaoInstalacao nova = new SolicitacaoInstalacao(ponto(dto.pontoId()), solicitante,
                dto.equipamentos(), softwares(dto));
        SolicitacaoInstalacao salva = solicitacoes.save(nova);
        auditoria.registrar(AcaoAuditoria.CRIACAO, salva, Map.of(), usuarioId); // RF28, como o BaseService
        return SolicitacaoInstalacaoResponseDTO.de(salva);
    }

    /** RF53 + RN19: edita so enquanto PENDENTE; de outra pessoa responde 404 (RN18). */
    @Transactional
    public SolicitacaoInstalacaoResponseDTO editar(Long id, SolicitacaoInstalacaoRequestDTO dto, Long usuarioId) {
        SolicitacaoInstalacao solicitacao = daPropriaPessoa(id, usuarioId);
        Map<String, Object> anterior = solicitacao.estadoAtual();
        solicitacao.alterar(ponto(dto.pontoId()), dto.equipamentos(), softwares(dto));
        auditoria.registrar(AcaoAuditoria.ALTERACAO, solicitacao, anterior, usuarioId); // RF28
        return SolicitacaoInstalacaoResponseDTO.de(solicitacao);
    }

    /** RF53 + QA-14: cancela so PENDENTE; de outra pessoa responde 404 (RN18). */
    @Transactional
    public void cancelar(Long id, Long usuarioId){
        SolicitacaoInstalacao solicitacao = daPropriaPessoa(id, usuarioId);
        Map<String, Object> anterior = solicitacao.estadoAtual();
        solicitacao.cancelar();
        auditoria.registrar(AcaoAuditoria.CANCELAMENTO, solicitacao, anterior, usuarioId); // RF28
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoInstalacaoResponseDTO> listarDoUsuario(Long usuarioId) {
        return solicitacoes.findBySolicitanteId(usuarioId).stream()
                .map(SolicitacaoInstalacaoResponseDTO::de)
                .toList();
    }

    /** RF42 + RN17: pendentes dos pontos da UC do fiscal logado, da mais antiga para a mais nova. */
    @Transactional(readOnly = true)
    public List<SolicitacaoInstalacaoResponseDTO> listarPendentes(Long usuarioId) {
        return daUc(StatusSolicitacao.PENDENTE, usuarioId);
    }

    /** RF44 + RN17: aprovadas, aguardando a instalacao. */
    @Transactional(readOnly = true)
    public List<SolicitacaoInstalacaoResponseDTO> listarAprovadas(Long usuarioId) {
        return daUc(StatusSolicitacao.APROVADA, usuarioId);
    }

    /** RF43 + RN17 + RN20: so PENDENTE (na entidade); grava avaliador e data do servidor. */
    @Transactional
    public void aprovar(Long id, Long avaliadorId) {
        SolicitacaoInstalacao solicitacao = daUcDoFiscal(id, avaliadorId);
        if (!solicitacao.getPonto().estaAtiva()) {
            throw new RegraNegocioException("Ponto de monitoramento inativo não pode ter instalação aprovada (RN20).");
        }
        Map<String, Object> anterior = solicitacao.estadoAtual();
        solicitacao.aprovar(avaliador(avaliadorId));
        auditoria.registrar(AcaoAuditoria.APROVACAO, solicitacao, anterior, avaliadorId); // RF28
    }

    /** RF45 + RN14 + RN17. */
    @Transactional
    public void reprovar(Long id, String justificativa, Long avaliadorId) {
        SolicitacaoInstalacao solicitacao = daUcDoFiscal(id, avaliadorId);
        Map<String, Object> anterior = solicitacao.estadoAtual();
        solicitacao.reprovar(avaliador(avaliadorId), justificativa);
        auditoria.registrar(AcaoAuditoria.REPROVACAO, solicitacao, anterior, avaliadorId); // RF28
    }

    /** RF44 + RN17 (RN20 e as especies na entidade). Auditoria como ALTERACAO: o AcaoAuditoria nao tem CONCLUSAO. */
    @Transactional
    public void concluir(Long id, List<List<String>> especiesPorSoftware, Long avaliadorId) {
        SolicitacaoInstalacao solicitacao = daUcDoFiscal(id, avaliadorId);
        Map<String, Object> anterior = solicitacao.estadoAtual();
        solicitacao.concluir(especiesPorSoftware);
        auditoria.registrar(AcaoAuditoria.ALTERACAO, solicitacao, anterior, avaliadorId); // RF28
    }

    private List<SolicitacaoInstalacaoResponseDTO> daUc(StatusSolicitacao status, Long usuarioId) {
        return solicitacoes.buscarPorStatusDaUc(status, ucDoFiscal(usuarioId)).stream()
                .map(SolicitacaoInstalacaoResponseDTO::de)
                .toList();
    }

    // RN17: pedido de ponto de outra UC e tratado como inexistente (mesma regra do PontoService e do SOLIC-004)
    private SolicitacaoInstalacao daUcDoFiscal(Long id, Long usuarioId) {
        Long uc = ucDoFiscal(usuarioId);
        SolicitacaoInstalacao solicitacao = solicitacoes.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitacao", id));
        if (!uc.equals(solicitacao.getPonto().getUnidadeConservacaoId())) {
            throw new RecursoNaoEncontradoException("Solicitacao", id);
        }
        return solicitacao;
    }

    // RN17: colaborador sem registro de fiscal nao avalia
    private Long ucDoFiscal(Long usuarioId) {
        return fiscais.findByUsuarioId(usuarioId)
                .map(Fiscal::getUnidadeConservacaoId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Somente um fiscal vinculado a uma UC pode avaliar solicitações (RN17)."));
    }

    // O colaborador logado existe: so a referencia, sem consulta (a FK avaliador_id guarda o vinculo)
    private Usuario avaliador(Long avaliadorId) {
        return usuarios.getReferenceById(avaliadorId);
    }

    private PontoMonitoramento ponto(Long pontoId) {
        return pontos.findById(pontoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ponto de monitoramento", pontoId));
    }

    private static List<DadosSoftware> softwares(SolicitacaoInstalacaoRequestDTO dto) {
        if (dto.softwares() == null) {
            return List.of();
        }
        return dto.softwares().stream()
                .map(s -> new DadosSoftware(s.nome(), s.urlDownload(), s.tipoLicenca(), s.objetivo()))
                .toList();
    }

    private SolicitacaoInstalacao daPropriaPessoa(Long id, Long usuarioId) {
        SolicitacaoInstalacao solicitacao = solicitacoes.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitacao", id));
        if (!solicitacao.getSolicitante().getId().equals(usuarioId)) {
            throw new RecursoNaoEncontradoException("Solicitacao", id);
        }
        return solicitacao;
    }
}