package br.ucsal.scmaf.acesso.service;

import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.service.BaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;


@Service
public class UsuarioService extends BaseService<Usuario> {

    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        super(usuarios, "Usuario");
        this.usuarios = usuarios;
    }

    @Override
    protected void validar(Usuario entidade, Usuario existente) {
        boolean pedeColaborador = entidade.getPerfis().contains(Perfil.COLABORADOR);
        boolean jaEraColaborador = existente != null && existente.getPerfis().contains(Perfil.COLABORADOR);
        if (pedeColaborador && !jaEraColaborador) {
            throw new RegraNegocioException(
                    "O perfil COLABORADOR e atribuido pelo cadastro de fiscal.", "PERFIL_COLABORADOR");
        }
        if (existente == null) {
            if (entidade.getSenhaHash() == null) {
                throw new RegraNegocioException("Informe a senha inicial.", "SENHA_INICIAL");
            }
            if (usuarios.existsByLoginIgnoreCase(entidade.getLogin())) {
                throw new RegraNegocioException(
                        "Ja existe um usuario com o login " + entidade.getLogin() + ".", "LOGIN_REPETIDO");
            }
        }
    }

    @Override
    protected void copiarDados(Usuario origem, Usuario destino) {
        Set<Perfil> perfis = new HashSet<>(origem.getPerfis());
        perfis.remove(Perfil.COLABORADOR);
        if (destino.getPerfis().contains(Perfil.COLABORADOR)) {
            perfis.add(Perfil.COLABORADOR);   // quem e fiscal continua fiscal (QA-12)
        }
        String telefone = origem.getContato() == null ? null : origem.getContato().getTelefone();
        destino.alterarDados(origem.getNome(), telefone);
        destino.definirPerfis(perfis);
    }

    @Override
    protected void aoInativar(Usuario entidade, String motivo, String descricao) {
        Long logado = idDoUsuarioLogado();
        if (logado != null && logado.equals(entidade.getId())) {
            throw new RegraNegocioException("O administrador nao pode inativar a si mesmo.", "AUTOINATIVACAO");
        }
        super.aoInativar(entidade, motivo, descricao);
    }

    @Override
    protected Specification<Usuario> especificacao(Map<String, String> filtro) {
        Specification<Usuario> spec = super.especificacao(filtro);

        String nome = filtro.get("nome");
        if (nome != null) {
            String padrao = "%" + nome.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), padrao));
        }
        String login = filtro.get("login");
        if (login != null) {
            String padrao = "%" + login.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("login")), padrao));
        }
        String perfil = filtro.get("perfil");
        if (perfil != null) {
            Perfil valor = converterPerfil(perfil);
            spec = spec.and((root, query, cb) -> cb.isMember(valor, root.<Set<Perfil>>get("perfis")));
        }
        return spec;
    }

    private static Perfil converterPerfil(String valor) {
        try {
            return Perfil.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Perfil invalido: " + valor);
        }
    }

    private static Long idDoUsuarioLogado() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        return autenticacao != null && autenticacao.getPrincipal() instanceof UsuarioAutenticado usuario
                ? usuario.getId()
                : null;
    }
}
