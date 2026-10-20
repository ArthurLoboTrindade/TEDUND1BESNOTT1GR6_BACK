package br.ucsal.scmaf.acesso.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.core.UsuarioLogado;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.domain.HistoricoStatusFiscal;
import br.ucsal.scmaf.acesso.domain.MotivoInativacaoFiscal;
import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.CredencialUsuario;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.cadastro.domain.OrgaoAmbientalGestor;
import br.ucsal.scmaf.cadastro.domain.Responsavel;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.cadastro.repository.UnidadeConservacaoRepository;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;

@ExtendWith(MockitoExtension.class)
class FiscalServiceTest {

    @Mock
    FiscalRepository fiscais;

    @Mock
    UsuarioRepository usuarios;

    @Mock
    UnidadeConservacaoRepository ucs;

    @Mock
    AuditoriaService auditoriaService;

    @Mock
    UsuarioLogado usuarioLogado;

    FiscalService service;

    @BeforeEach
    void preparar() {
        service = new FiscalService(fiscais, usuarios, ucs);
        service.setAuditoriaService(auditoriaService);
        service.setUsuarioLogado(usuarioLogado);
    }

    @AfterEach
    void sair() {
        SecurityContextHolder.clearContext();
    }

    private static UnidadeConservacao uc(Long id, boolean ativa) {
        OrgaoAmbientalGestor oag = new OrgaoAmbientalGestor("OAG", "Orgao", null, new Responsavel("Diretor", null, null, null));
        UnidadeConservacao uc = new UnidadeConservacao("UC" + id, "Unidade " + id, null,
                new Responsavel("Gestor", null, null, null), oag);
        ReflectionTestUtils.setField(uc, "id", id);
        if (!ativa) {
            uc.inativar("OUTRO");
        }
        return uc;
    }

    private static Fiscal fiscal(Long id, String hash, String matricula) {
        return fiscal(id, hash, matricula, uc(5L, true));
    }

    private static Fiscal fiscal(Long id, String hash, String matricula, UnidadeConservacao uc) {
        Usuario u = new Usuario("fiscal@scmaf.local", hash, "Fulano",
                new Contato("fiscal@scmaf.local", "71999990000"), Set.of(Perfil.COLABORADOR));
        Fiscal f = new Fiscal(u, matricula, uc);
        ReflectionTestUtils.setField(f, "id", id);
        return f;
    }

    private static void logarComo(Long id) {
        UsuarioAutenticado principal = UsuarioAutenticado.de(
                new CredencialUsuario(id, "admin@scmaf.local", null, "Admin", true, Set.of("ADMINISTRADOR")));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void criarSemSenhaInicialRecusa() {
        assertThatThrownBy(() -> service.criar(fiscal(null, null, "F-9")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Informe a senha inicial.");
        verify(usuarios, never()).save(any());
    }

    @Test
    void criarComLoginRepetidoRecusa() {
        when(usuarios.existsByLoginIgnoreCase("fiscal@scmaf.local")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(fiscal(null, "$2a$10$x", "F-9")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("login");
        verify(fiscais, never()).saveAndFlush(any());
    }

    @Test
    void criarComMatriculaRepetidaRecusa() {
        when(fiscais.existsByMatriculaIgnoreCase("F-9")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(fiscal(null, "$2a$10$x", "F-9")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("matricula");
        verify(usuarios, never()).save(any());
    }

    @Test
    void criarSalvaUsuarioAntesDoFiscal() {
        Fiscal novo = fiscal(null, "$2a$10$x", "F-9");

        service.criar(novo);

        InOrder ordem = inOrder(usuarios, fiscais);
        ordem.verify(usuarios).save(novo.getUsuario());
        ordem.verify(fiscais).saveAndFlush(novo);
    }

    @Test
    void editarTrocaDadosMasNaoOLogin() {
        Fiscal existente = fiscal(1L, "$2a$10$x", "F-1");
        when(fiscais.findById(1L)).thenReturn(Optional.of(existente));
        Usuario outro = new Usuario("outro@scmaf.local", null, "Ciclano",
                new Contato("outro@scmaf.local", "71888880000"), Set.of(Perfil.COLABORADOR));

        service.atualizar(1L, new Fiscal(outro, "F-2", uc(7L, true)));

        assertThat(existente.getMatricula()).isEqualTo("F-2");
        assertThat(existente.getUnidadeConservacaoId()).isEqualTo(7L);
        assertThat(existente.getUsuario().getNome()).isEqualTo("Ciclano");
        assertThat(existente.getUsuario().getContato().getTelefone()).isEqualTo("71888880000");
        assertThat(existente.getUsuario().getLogin()).isEqualTo("fiscal@scmaf.local");
    }

    @Test
    void editarComMatriculaDeOutroFiscalRecusa() {
        when(fiscais.findById(1L)).thenReturn(Optional.of(fiscal(1L, "$2a$10$x", "F-1")));
        when(fiscais.existsByMatriculaIgnoreCaseAndIdNot("F-2", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar(1L, fiscal(null, null, "F-2")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("matricula");
    }

    @Test
    void inativarSemMotivoRecusa() {
        Fiscal existente = fiscal(1L, "$2a$10$x", "F-1");
        when(fiscais.findById(1L)).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.inativar(1L, null, "sem motivo"))
                .isInstanceOf(RegraNegocioException.class);
        assertThat(existente.getStatus()).isEqualTo(StatusCadastro.ATIVO);
        assertThat(existente.getHistorico()).isEmpty();
    }

    @Test
    void inativarComMotivoGravaHistoricoComAutor() {
        Fiscal existente = fiscal(1L, "$2a$10$x", "F-1");
        when(fiscais.findById(1L)).thenReturn(Optional.of(existente));
        logarComo(9L);

        service.inativar(1L, "afastamento", "licenca medica");

        assertThat(existente.getStatus()).isEqualTo(StatusCadastro.INATIVO);
        HistoricoStatusFiscal linha = existente.getHistorico().get(0);
        assertThat(linha.getMotivo()).isEqualTo(MotivoInativacaoFiscal.AFASTAMENTO);
        assertThat(linha.getDescricao()).isEqualTo("licenca medica");
        assertThat(linha.getRegistradoPor()).isEqualTo(9L);
    }

    @Test
    void reativarGravaHistoricoComAutor() {
        Fiscal existente = fiscal(1L, "$2a$10$x", "F-1");
        existente.inativar(MotivoInativacaoFiscal.OUTRO, null, 1L);
        when(fiscais.findById(1L)).thenReturn(Optional.of(existente));
        logarComo(9L);

        service.reativar(1L);

        assertThat(existente.getStatus()).isEqualTo(StatusCadastro.ATIVO);
        assertThat(existente.getHistorico()).hasSize(2);
        HistoricoStatusFiscal linha = existente.getHistorico().get(1);
        assertThat(linha.getStatusNovo()).isEqualTo(StatusCadastro.ATIVO);
        assertThat(linha.getRegistradoPor()).isEqualTo(9L);
    }

    @Test
    void criarComUcInativaRecusa() {                           // RN20
        assertThatThrownBy(() -> service.criar(fiscal(null, "$2a$10$x", "F-9", uc(9L, false))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("inativa");
        verify(usuarios, never()).save(any());
    }

    @Test
    void editarTrocandoParaUcInativaRecusa() {                 // RN20
        when(fiscais.findById(1L)).thenReturn(Optional.of(fiscal(1L, "$2a$10$x", "F-1")));

        assertThatThrownBy(() -> service.atualizar(1L, fiscal(null, null, "F-1", uc(9L, false))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("inativa");
    }

    @Test
    void editarSemTrocarUcQueFicouInativaPermite() {
        UnidadeConservacao inativa = uc(5L, false);
        Fiscal existente = fiscal(1L, "$2a$10$x", "F-1", inativa);
        when(fiscais.findById(1L)).thenReturn(Optional.of(existente));

        service.atualizar(1L, fiscal(null, null, "F-2", inativa));

        assertThat(existente.getMatricula()).isEqualTo("F-2");
    }

    @Test
    void ucInexistenteDa404() {                                // RN05
        when(ucs.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.unidadeConservacao(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}