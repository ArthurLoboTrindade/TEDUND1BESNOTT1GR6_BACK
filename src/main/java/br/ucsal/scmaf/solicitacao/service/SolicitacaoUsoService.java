package br.ucsal.scmaf.solicitacao.service;

import java.util.List;
import java.util.Map;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.solicitacao.domain.JanelaUso;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoUsoRequestDTO;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoUsoResponseDTO;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoUsoRepository;


@Service
public class SolicitacaoUsoService {

    private final SolicitacaoUsoRepository solicitacoes;
    private final PontoRepository pontos;
    private final UsuarioRepository usuarios;
    private final ValidadorSobreposicao validador;
    private final EntityManager entityManager;
    private final AuditoriaService auditoria;
    private final FiscalRepository fiscais;

    public SolicitacaoUsoService(SolicitacaoUsoRepository solicitacoes, PontoRepository pontos,UsuarioRepository usuarios,
    ValidadorSobreposicao validador, EntityManager entityManager, AuditoriaService auditoria, FiscalRepository fiscais) {
        this.solicitacoes = solicitacoes;
        this.pontos = pontos;
        this.usuarios = usuarios;this.validador = validador;
        this.entityManager = entityManager;
        this.auditoria = auditoria;
        this.fiscais = fiscais;
    }

    /** RF47. */
    @Transactional
    public SolicitacaoUsoResponseDTO criar(SolicitacaoUsoRequestDTO dto, Long usuarioId) {
        Usuario solicitante = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario", usuarioId));
        PontoMonitoramento ponto = pontos.findById(dto.pontoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ponto de monitoramento", dto.pontoId()));

        // RN20 (ponto inativo) e RN22 (data) ficam no construtor do teu Solicitacao
        SolicitacaoUso nova = new SolicitacaoUso(ponto, solicitante, dto.dataUso(), dto.horaInicio(), dto.horaFim());
        SolicitacaoUso salva = solicitacoes.save(nova);
        auditoria.registrar(AcaoAuditoria.CRIACAO, salva, Map.of(), usuarioId); // RF28
        return SolicitacaoUsoResponseDTO.de(salva);
    }

    /** RF48 + RN19: edita so enquanto PENDENTE; de outra pessoa responde 404 (RN18). */
    @Transactional
    public SolicitacaoUsoResponseDTO editar(Long id, SolicitacaoUsoRequestDTO dto, Long usuarioId) {
        SolicitacaoUso solicitacao = daPropriaPessoa(id, usuarioId);
        PontoMonitoramento ponto = pontos.findById(dto.pontoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ponto de monitoramento", dto.pontoId()));
        Map<String, Object> anterior = solicitacao.estadoAtual();
        solicitacao.alterar(ponto, dto.dataUso(), dto.horaInicio(), dto.horaFim());
        auditoria.registrar(AcaoAuditoria.ALTERACAO, solicitacao, anterior, usuarioId); // RF28
        return SolicitacaoUsoResponseDTO.de(solicitacao);
    }

    /** RF49 + RN18: so o proprio solicitante cancela; de outra pessoa responde 404. */
    @Transactional
    public void cancelar(Long id, Long usuarioId) {
        SolicitacaoUso solicitacao = daPropriaPessoa(id, usuarioId);
        Map<String, Object> anterior = solicitacao.estadoAtual();
        solicitacao.cancelar();
        auditoria.registrar(AcaoAuditoria.CANCELAMENTO, solicitacao, anterior, usuarioId); // RF28
    }

    /** RF50: as solicitacoes do usuario logado. */
    @Transactional(readOnly = true)
    public List<SolicitacaoUsoResponseDTO> listarDoUsuario(Long usuarioId) {
        return solicitacoes.findBySolicitanteId(usuarioId).stream()
                .map(SolicitacaoUsoResponseDTO::de)
                .toList();
    }

    /** RF39: pendentes, da mais antiga para a mais nova. PENDENTE: filtrar pela UC do colaborador (RN17). */
    @Transactional(readOnly = true)
    public List<SolicitacaoUsoResponseDTO> listarPendentes(Long usuarioId) {
        return solicitacoes.findByStatusAndPontoUnidadeConservacaoIdOrderByDataSolicitacaoAsc(StatusSolicitacao.PENDENTE, ucDoFiscal(usuarioId)).stream()
                .map(SolicitacaoUsoResponseDTO::de)
                .toList();
    }

    /** RF40: aprovar, na ordem do card e numa unica transacao. */
    @Transactional
    public void aprovar(Long id, Long avaliadorId) {
        SolicitacaoUso solicitacao = daUcDoFiscal(id, avaliadorId);

        // 1. so PENDENTE (antes da trava, para nao confundir com RN11)
        if (!solicitacao.getStatus().podeIrPara(StatusSolicitacao.APROVADA)) {
            throw new RegraNegocioException("Apenas solicitações em estado PENDENTE podem ser aprovadas.");
        }
        Map<String, Object> anterior = solicitacao.estadoAtual();

        // 2. RNF18: SELECT ... FOR UPDATE no ponto e estado recarregado do banco
        PontoMonitoramento ponto = (PontoMonitoramento) Hibernate.unproxy(solicitacao.getPonto());
        entityManager.refresh(ponto, LockModeType.PESSIMISTIC_WRITE);

        // 3. RN11
        if (!ponto.estaDisponivel()) {
            throw new RegraNegocioException("Ponto inativo ou indisponível não pode ter solicitação aprovada.");
        }

        // 4. RN12
        List<JanelaUso> aprovadas = solicitacoes
                .findConflitos(ponto.getId(), solicitacao.getDataUso(), StatusSolicitacao.APROVADA).stream()
                .map(SolicitacaoUso::getJanelaUso)
                .toList();
        validador.validar(solicitacao.getJanelaUso(), aprovadas);

        // 5. RN13 e 6. avaliador e data
        ponto.reservar();
        solicitacao.aprovar(avaliador(avaliadorId));

        auditoria.registrar(AcaoAuditoria.APROVACAO, solicitacao, anterior, avaliadorId);
    }

    /** RF41 + RN14. */
    @Transactional
    public void reprovar(Long id, String justificativa, Long avaliadorId) {
        SolicitacaoUso solicitacao = daUcDoFiscal(id, avaliadorId);
        Map<String, Object> anterior = solicitacao.estadoAtual();

        solicitacao.reprovar(avaliador(avaliadorId), justificativa);

        auditoria.registrar(AcaoAuditoria.REPROVACAO, solicitacao, anterior, avaliadorId);
    }

    /** RF51 + RN13 + RN18: so o proprio solicitante; o ponto volta a DISPONIVEL. */
    @Transactional
    public void confirmarLiberacao(Long id, Long usuarioId) {
        SolicitacaoUso solicitacao = daPropriaPessoa(id, usuarioId);
        Map<String, Object> anterior = solicitacao.estadoAtual();

        solicitacao.confirmarLiberacao();

        auditoria.registrar(AcaoAuditoria.LIBERACAO, solicitacao, anterior, usuarioId);
    }

    private SolicitacaoUso buscar(Long id) {
        return solicitacoes.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitacao", id));
    }

    private SolicitacaoUso daUcDoFiscal(Long id, Long usuarioId) {
        SolicitacaoUso solicitacao = buscar(id);
        if (!ucDoFiscal(usuarioId).equals(solicitacao.getPonto().getUnidadeConservacaoId())) {
            throw new RecursoNaoEncontradoException("Solicitacao", id);
        }
        return solicitacao;
    }

    // RN17: colaborador sem registro de fiscal nao avalia (mesma regra do PontoService)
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

    // RN18: a solicitacao de outra pessoa e tratada como inexistente
    private SolicitacaoUso daPropriaPessoa(Long id, Long usuarioId) {
        SolicitacaoUso solicitacao = solicitacoes.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitacao", id));
        if (!solicitacao.getSolicitante().getId().equals(usuarioId)) {
            throw new RecursoNaoEncontradoException("Solicitacao", id);
        }
        return solicitacao;
    }
}