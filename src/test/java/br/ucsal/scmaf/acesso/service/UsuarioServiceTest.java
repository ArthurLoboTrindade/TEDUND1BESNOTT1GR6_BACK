package br.ucsal.scmaf.acesso.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import br.ucsal.scmaf.acesso.domain.Contato;
import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.CredencialUsuario;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;


import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.core.UsuarioLogado;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    UsuarioRepository usuarios;

    UsuarioService service;
    
    AuditoriaService auditoriaService;
    UsuarioLogado usuarioLogado;
    
    @BeforeEach
    void preparar() {
        service = new UsuarioService(usuarios);

        auditoriaService = mock(AuditoriaService.class);
        usuarioLogado = mock(UsuarioLogado.class);

        service.setAuditoriaService(auditoriaService);
        service.setUsuarioLogado(usuarioLogado);
    }

    @AfterEach
    void sair() {
        SecurityContextHolder.clearContext();
    }

    private static Usuario usuario(Long id, String login, String hash, Perfil... perfis) {
        Usuario u = new Usuario(login, hash, "Fulano", new Contato(login, null), Set.of(perfis));
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }

    private static void logarComo(Long id) {
        UsuarioAutenticado principal = UsuarioAutenticado.de(
                new CredencialUsuario(id, "admin@scmaf.local", null, "Admin", true, Set.of("ADMINISTRADOR")));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void criarComPerfilColaboradorRecusa() {
        Usuario novo = usuario(null, "novo@scmaf.local", "$2a$10$x", Perfil.COLABORADOR);

        assertThatThrownBy(() -> service.criar(novo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("cadastro de fiscal");
        verify(usuarios, never()).saveAndFlush(any());
    }

    @Test
    void criarSemSenhaInicialRecusa() {
        Usuario novo = usuario(null, "novo@scmaf.local", null, Perfil.USUARIO);

        assertThatThrownBy(() -> service.criar(novo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Informe a senha inicial.");
        verify(usuarios, never()).saveAndFlush(any());
    }

    @Test
    void criarComLoginRepetidoRecusa() {
        Usuario novo = usuario(null, "novo@scmaf.local", "$2a$10$x", Perfil.USUARIO);
        when(usuarios.existsByLoginIgnoreCase("novo@scmaf.local")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(novo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Ja existe");
        verify(usuarios, never()).saveAndFlush(any());
    }

    @Test
    void criarComDadosValidosSalva() {
        Usuario novo = usuario(null, "novo@scmaf.local", "$2a$10$x", Perfil.USUARIO, Perfil.ADMINISTRADOR);
        when(usuarios.existsByLoginIgnoreCase("novo@scmaf.local")).thenReturn(false);
        when(usuarios.saveAndFlush(novo)).thenReturn(novo);
        
        assertThat(service.criar(novo)).isSameAs(novo);
    }

    @Test
    void editarTrocaNomeTelefoneEPerfisMasNaoOLogin() {
        Usuario existente = usuario(3L, "fulano@scmaf.local", "$2a$10$x", Perfil.USUARIO);
        when(usuarios.findById(3L)).thenReturn(Optional.of(existente));
        Usuario dados = new Usuario("outro@scmaf.local", null, "Novo Nome",
                new Contato("outro@scmaf.local", "71999990000"), Set.of(Perfil.ADMINISTRADOR));

        service.atualizar(3L, dados);

        assertThat(existente.getLogin()).isEqualTo("fulano@scmaf.local");
        assertThat(existente.getNome()).isEqualTo("Novo Nome");
        assertThat(existente.getContato().getTelefone()).isEqualTo("71999990000");
        assertThat(existente.getPerfis()).containsExactly(Perfil.ADMINISTRADOR);
    }

    @Test
    void editarMantemColaboradorDeQuemEhFiscal() {
        Usuario fiscal = usuario(2L, "fiscal@scmaf.local", "$2a$10$x", Perfil.COLABORADOR);
        when(usuarios.findById(2L)).thenReturn(Optional.of(fiscal));
        Usuario dados = usuario(null, "fiscal@scmaf.local", null, Perfil.USUARIO);

        service.atualizar(2L, dados);

        assertThat(fiscal.getPerfis()).containsExactlyInAnyOrder(Perfil.COLABORADOR, Perfil.USUARIO);
    }

    @Test
    void editarAtribuindoColaboradorRecusa() {
        Usuario existente = usuario(3L, "fulano@scmaf.local", "$2a$10$x", Perfil.USUARIO);
        when(usuarios.findById(3L)).thenReturn(Optional.of(existente));
        Usuario dados = usuario(null, "fulano@scmaf.local", null, Perfil.USUARIO, Perfil.COLABORADOR);

        assertThatThrownBy(() -> service.atualizar(3L, dados))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("cadastro de fiscal");
        assertThat(existente.getPerfis()).containsExactly(Perfil.USUARIO);
    }

    @Test
    void administradorNaoInativaASiMesmo() {
        logarComo(1L);
        Usuario admin = usuario(1L, "admin@scmaf.local", "$2a$10$x", Perfil.ADMINISTRADOR);
        when(usuarios.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.inativar(1L, null, null))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("si mesmo");
        assertThat(admin.getStatus()).isEqualTo(StatusCadastro.ATIVO);
        verify(usuarios, never()).save(any());
    }

    @Test
    void administradorInativaOutroUsuario() {
        logarComo(1L);
        Usuario outro = usuario(3L, "fulano@scmaf.local", "$2a$10$x", Perfil.USUARIO);
        when(usuarios.findById(3L)).thenReturn(Optional.of(outro));

        service.inativar(3L, null, null);

        assertThat(outro.getStatus()).isEqualTo(StatusCadastro.INATIVO);
        verify(usuarios).save(outro);
    }
}