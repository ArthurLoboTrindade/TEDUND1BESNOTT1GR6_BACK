package br.ucsal.scmaf.acesso.service;

import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * O hash vem do banco, nao da sessao: o UsuarioAutenticado apaga a senha depois do login.
 */

@Service
@Transactional
public class TrocaSenhaService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public TrocaSenhaService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    public void trocar(Long usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario", usuarioId));

        if (!encoder.matches(senhaAtual, usuario.getSenhaHash())) {
            throw new RegraNegocioException("Senha atual incorreta.", "SENHA_ATUAL_INCORRETA");
        }
        if (encoder.matches(novaSenha, usuario.getSenhaHash())) {
            throw new RegraNegocioException("A nova senha deve ser diferente da atual.", "SENHA_REPETIDA");
        }

        usuario.alterarSenha(encoder.encode(novaSenha));   // RNF08: BCrypt fator 10 (SecurityConfig)
        usuario.registrarAutor(usuarioId);
        usuarios.save(usuario);
    }
}
