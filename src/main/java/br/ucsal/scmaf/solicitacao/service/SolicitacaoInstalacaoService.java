package br.ucsal.scmaf.solicitacao.service;

import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.ponto.domain.DadosSoftware;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoInstalacaoRequestDTO;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoInstalacaoResponseDTO;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoInstalacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SolicitacaoInstalacaoService {

    private final SolicitacaoInstalacaoRepository solicitacoes;
    private final PontoRepository pontos;
    private final UsuarioRepository usuarios;

    public SolicitacaoInstalacaoService(SolicitacaoInstalacaoRepository solicitacoes, PontoRepository pontos,
                                        UsuarioRepository usuarios) {
        this.solicitacoes = solicitacoes;
        this.pontos = pontos;
        this.usuarios = usuarios;
    }

    /** RF52: solicitante e data vem do servidor (RN22); ponto inativo e recusado na entidade (RN20). */
    @Transactional
    public SolicitacaoInstalacaoResponseDTO criar(SolicitacaoInstalacaoRequestDTO dto, Long usuarioId) {
        Usuario solicitante = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario", usuarioId));
        SolicitacaoInstalacao nova = new SolicitacaoInstalacao(ponto(dto.pontoId()), solicitante,
                dto.equipamentos(), softwares(dto));
        return SolicitacaoInstalacaoResponseDTO.de(solicitacoes.save(nova));
    }

    /** RF53 + RN19: edita so enquanto PENDENTE; de outra pessoa responde 404 (RN18). */
    @Transactional
    public SolicitacaoInstalacaoResponseDTO editar(Long id, SolicitacaoInstalacaoRequestDTO dto, Long usuarioId) {
        SolicitacaoInstalacao solicitacao = daPropriaPessoa(id, usuarioId);
        solicitacao.alterar(ponto(dto.pontoId()), dto.equipamentos(), softwares(dto));
        return SolicitacaoInstalacaoResponseDTO.de(solicitacao);
    }

    /** RF53 + QA-14: cancela so PENDENTE; de outra pessoa responde 404 (RN18). */
    @Transactional
    public void cancelar(Long id, Long usuarioId) {
        daPropriaPessoa(id, usuarioId).cancelar();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoInstalacaoResponseDTO> listarDoUsuario(Long usuarioId) {
        return solicitacoes.findBySolicitanteId(usuarioId).stream()
                .map(SolicitacaoInstalacaoResponseDTO::de)
                .toList();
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
