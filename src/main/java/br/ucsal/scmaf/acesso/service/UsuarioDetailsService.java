package br.ucsal.scmaf.acesso.service;

import br.ucsal.scmaf.acesso.repository.CredencialRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final CredencialRepository credenciais;

    public UsuarioDetailsService(CredencialRepository credenciais) {
        this.credenciais = credenciais;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        String loginInformado = login == null ? "" : login.trim();
        return credenciais.buscarPorLogin(loginInformado)
                .map(UsuarioAutenticado::de)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado"));
    }
}