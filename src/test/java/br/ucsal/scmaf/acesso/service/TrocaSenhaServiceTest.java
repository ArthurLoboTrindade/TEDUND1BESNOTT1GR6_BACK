package br.ucsal.scmaf.acesso.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;

@ExtendWith(MockitoExtension.class)
class TrocaSenhaServiceTest {

    // Fator 4 so para o teste ficar rapido; em producao o SecurityConfig usa 10.
    final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

    @Mock
    UsuarioRepository usuarios;

    TrocaSenhaService service;
    Usuario usuario;

    @BeforeEach
    void preparar() {
        service = new TrocaSenhaService(usuarios, encoder);
        usuario = new Usuario("teste@scmaf.local", encoder.encode("Antiga@2026"), "Teste", null,
                Set.of(Perfil.USUARIO));
    }

    @Test
    void senhaAtualCertaGravaHashNovo() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(usuario));

        service.trocar(1L, "Antiga@2026", "Nova@2026");

        assertThat(encoder.matches("Nova@2026", usuario.getSenhaHash())).isTrue();
        assertThat(encoder.matches("Antiga@2026", usuario.getSenhaHash())).isFalse();
        assertThat(usuario.getSenhaHash()).startsWith("$2a$");
        assertThat(usuario.getAtualizadoPor()).isEqualTo(1L);
        verify(usuarios).save(usuario);
    }

    @Test
    void senhaAtualErradaRecusaENaoMuda() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(usuario));
        String hashAntes = usuario.getSenhaHash();

        assertThatThrownBy(() -> service.trocar(1L, "errada", "Nova@2026"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Senha atual incorreta.");

        assertThat(usuario.getSenhaHash()).isEqualTo(hashAntes);
        verify(usuarios, never()).save(any());
    }

    @Test
    void novaIgualAAtualRecusa() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(usuario));

        assertThatThrownBy(() -> service.trocar(1L, "Antiga@2026", "Antiga@2026"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("diferente da atual");

        verify(usuarios, never()).save(any());
    }

    @Test
    void usuarioInexistenteDa404() {
        when(usuarios.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.trocar(99L, "Antiga@2026", "Nova@2026"))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
