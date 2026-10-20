package br.ucsal.scmaf.acesso.service;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.dto.HistoricoStatusFiscalResponse;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.cadastro.repository.UnidadeConservacaoRepository;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.service.BaseService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class FiscalService extends BaseService<Fiscal> {

    private final FiscalRepository fiscais;
    private final UsuarioRepository usuarios;
    private final UnidadeConservacaoRepository ucs;

    public FiscalService(FiscalRepository fiscais, UsuarioRepository usuarios, UnidadeConservacaoRepository ucs) {
        super(fiscais, "Fiscal");
        this.fiscais = fiscais;
        this.usuarios = usuarios;
        this.ucs = ucs;
    }

    @Transactional(readOnly = true)
    public UnidadeConservacao unidadeConservacao(Long id) {
        return ucs.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Unidade de conservacao", id));
    }

    /** RF21: o usuario (perfil COLABORADOR) e o fiscal nascem na mesma transacao. */
    @Override
    @Transactional
    public Fiscal criar(Fiscal fiscal) {
        validar(fiscal, null);
        usuarios.save(fiscal.getUsuario());
        return fiscais.saveAndFlush(fiscal);
    }

    @Override
    protected void validar(Fiscal fiscal, Fiscal existente) {
        boolean trocouUc = existente == null
                || !Objects.equals(existente.getUnidadeConservacaoId(), fiscal.getUnidadeConservacaoId());
        if (trocouUc && !fiscal.getUnidadeConservacao().estaAtiva()) {
            throw new RegraNegocioException("A unidade de conservacao " + fiscal.getUnidadeConservacao().getSigla()
                    + " esta inativa e nao recebe fiscal.", "UC_INATIVA");
        }
        if (existente == null) {
            Usuario usuario = fiscal.getUsuario();
            if (usuario.getSenhaHash() == null) {
                throw new RegraNegocioException("Informe a senha inicial.", "SENHA_INICIAL");
            }
            if (usuarios.existsByLoginIgnoreCase(usuario.getLogin())) {
                throw new RegraNegocioException(
                        "Ja existe um usuario com o login " + usuario.getLogin() + ".", "LOGIN_REPETIDO");
            }
            if (fiscais.existsByMatriculaIgnoreCase(fiscal.getMatricula())) {
                throw matriculaRepetida(fiscal.getMatricula());
            }
        } else if (fiscais.existsByMatriculaIgnoreCaseAndIdNot(fiscal.getMatricula(), existente.getId())) {
            throw matriculaRepetida(fiscal.getMatricula());
        }
    }

    /** RF22: nome e telefone vao para o Usuario; matricula e UC ficam no Fiscal. Login nao muda. */
    @Override
    protected void copiarDados(Fiscal origem, Fiscal destino) {
        Usuario dados = origem.getUsuario();
        String telefone = dados.getContato() == null ? null : dados.getContato().getTelefone();
        destino.getUsuario().alterarDados(dados.getNome(), telefone);
        destino.alterarDados(origem.getMatricula(), origem.getUnidadeConservacao());
    }

    @Override
    protected void aoInativar(Fiscal fiscal, String motivo, String descricao) {
        fiscal.inativar(Fiscal.converterMotivo(motivo), descricao, idDoUsuarioLogado());
    }

    @Override
    protected void aoReativar(Fiscal fiscal) {
        fiscal.reativar(idDoUsuarioLogado());
    }

    /** RF25: mapeado aqui dentro porque o historico e LAZY. Ordem: @OrderBy("data DESC"). */
    @Transactional(readOnly = true)
    public List<HistoricoStatusFiscalResponse> historico(Long id) {
        return buscarPorId(id).getHistorico().stream()
                .map(HistoricoStatusFiscalResponse::de)
                .toList();
    }

    private static RegraNegocioException matriculaRepetida(String matricula) {
        return new RegraNegocioException(
                "Ja existe um fiscal com a matricula " + matricula + ".", "MATRICULA_REPETIDA");
    }

    private static Long idDoUsuarioLogado() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        return autenticacao != null && autenticacao.getPrincipal() instanceof UsuarioAutenticado usuario
                ? usuario.getId()
                : null;
    }
}
