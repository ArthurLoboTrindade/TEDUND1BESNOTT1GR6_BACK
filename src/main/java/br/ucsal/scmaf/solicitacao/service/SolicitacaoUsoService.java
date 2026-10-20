package br.ucsal.scmaf.solicitacao.service;

import java.util.List;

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

    public SolicitacaoUsoService(SolicitacaoUsoRepository solicitacoes, PontoRepository pontos,
            UsuarioRepository usuarios) {
        this.solicitacoes = solicitacoes;
        this.pontos = pontos;
        this.usuarios = usuarios;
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
        return SolicitacaoUsoResponseDTO.de(solicitacoes.save(nova));
    }

    /** RF48 + RN19: edita so enquanto PENDENTE; de outra pessoa responde 404 (RN18). */
    @Transactional
    public SolicitacaoUsoResponseDTO editar(Long id, SolicitacaoUsoRequestDTO dto, Long usuarioId) {
        SolicitacaoUso solicitacao = daPropriaPessoa(id, usuarioId);
        PontoMonitoramento ponto = pontos.findById(dto.pontoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ponto de monitoramento", dto.pontoId()));
        solicitacao.alterar(ponto, dto.dataUso(), dto.horaInicio(), dto.horaFim());
        return SolicitacaoUsoResponseDTO.de(solicitacao);
    }

    /** RF49 + RN18: so o proprio solicitante cancela; de outra pessoa responde 404. */
    @Transactional
    public void cancelar(Long id, Long usuarioId) {
        daPropriaPessoa(id, usuarioId).cancelar();
    }

    /** RF50: as solicitacoes do usuario logado. */
    @Transactional(readOnly = true)
    public List<SolicitacaoUsoResponseDTO> listarDoUsuario(Long usuarioId) {
        return solicitacoes.findBySolicitanteId(usuarioId).stream()
                .map(SolicitacaoUsoResponseDTO::de)
                .toList();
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