package br.ucsal.scmaf.solicitacao.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoUsoRepository;
import org.springframework.transaction.annotation.Transactional;


@Service 
public class SolicitacaoUsoService {
   private final SolicitacaoUsoRepository solicitacaoUsoRepository;
    private final PontoRepository pontoRepository; 

    public SolicitacaoUsoService(SolicitacaoUsoRepository solicitacaoUsoRepository, PontoRepository pontoRepository) {
        this.solicitacaoUsoRepository = solicitacaoUsoRepository;
        this.pontoRepository = pontoRepository;
    
}
@Transactional
    public SolicitacaoUso criar(Long pontoId, Usuario solicitante, LocalDate dataUso, LocalTime horaInicio, LocalTime horaFim) {
        PontoMonitoramento ponto = pontoRepository.findById(pontoId)
                .orElseThrow(() -> new RegraNegocioException("Ponto de monitoramento não encontrado."));

        // RN20: Ponto inativo não recebe solicitação -> 422 (tratado globalmente na exception)
        if (!ponto.estaAtiva()) {
            throw new RegraNegocioException("Ponto de monitoramento inativo não pode receber solicitações.");
        }

        // Cria a solicitação (validando JanelaUso internamente: RN15, QA-16)
        SolicitacaoUso novaSolicitacao = new SolicitacaoUso(ponto, solicitante, dataUso, horaInicio, horaFim);

        // Validação de conflitos com reservas já APROVADAS no mesmo ponto e data
        List<SolicitacaoUso> conflitos = solicitacaoUsoRepository.findConflitos(pontoId, dataUso);
        for (SolicitacaoUso existente : conflitos) {
            if (novaSolicitacao.conflitaCom(existente)) {
                throw new RegraNegocioException("Conflito de horário: já existe uma reserva aprovada para este ponto no intervalo selecionado.");
            }
        }

        return solicitacaoUsoRepository.save(novaSolicitacao);
    }

    @Transactional
    public void cancelar(Long id, Usuario usuarioLogado) {
        SolicitacaoUso solicitacao = solicitacaoUsoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Solicitação não encontrada."));

        // RN18: O usuário só altera as próprias solicitações -> se for de outro, deve retornar 404/Erro
        if (!solicitacao.getSolicitante().equals(usuarioLogado)) {
            throw new RegraNegocioException("Solicitação não encontrada para o usuário atual.");
        }

        // QA-14 / RF49: Apenas PENDENTE pode ser cancelada
        solicitacao.cancelar();
        solicitacaoUsoRepository.save(solicitacao);
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoUso> listarPorUsuario(Usuario usuario) {
        return solicitacaoUsoRepository.findBySolicitante(usuario);
    }
}