package br.ucsal.scmaf.acesso.service;

import br.ucsal.scmaf.core.UsuarioLogado;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioLogadoService implements UsuarioLogado {

    @Override
    public Optional<Long> id() {
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null) {
            return Optional.empty();
        }

        Object principal = autenticacao.getPrincipal();

        if (principal instanceof UsuarioAutenticado usuario) {
            return Optional.ofNullable(usuario.getId());
        }

        return Optional.empty();
    }
}