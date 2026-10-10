package br.ucsal.scmaf.acesso.service;

import br.ucsal.scmaf.acesso.repository.CredencialUsuario;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public final class UsuarioAutenticado implements UserDetails, CredentialsContainer {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String login;
    private final String nome;
    private final boolean ativo;
    private final Set<String> perfis;
    private final List<GrantedAuthority> authorities;
    private String senhaHash;

    private UsuarioAutenticado(Long id, String login, String senhaHash, String nome,
                               boolean ativo, Set<String> perfis) {
        this.id = id;
        this.login = login;
        this.senhaHash = senhaHash;
        this.nome = nome;
        this.ativo = ativo;
        this.perfis = Set.copyOf(perfis);
        this.authorities = this.perfis.stream()
                .map(perfil -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + perfil))
                .toList();
    }

    public static UsuarioAutenticado de(CredencialUsuario credencial) {
        return new UsuarioAutenticado(credencial.id(), credencial.login(), credencial.senhaHash(),
                credencial.nome(), credencial.ativo(), credencial.perfis());
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public Set<String> getPerfis() { return perfis; }

    @Override public String getUsername() { return login; }
    @Override public String getPassword() { return senhaHash; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override public boolean isEnabled() { return ativo; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }

    @Override
    public void eraseCredentials() {
        this.senhaHash = null;
    }

    @Override
    public String toString() {
        return "UsuarioAutenticado[id=" + id + ", login=" + login + ", perfis=" + perfis + "]";
    }
}