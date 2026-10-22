package br.ucsal.scmaf.relatorio.web;

import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import br.ucsal.scmaf.ponto.dto.PontoResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioFiscaisResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioHierarquicoResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioSolicitacoesResponse;
import br.ucsal.scmaf.relatorio.dto.SolicitacaoRelatorioLinha;
import br.ucsal.scmaf.relatorio.service.RelatorioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService relatorios;

    public RelatorioController(RelatorioService relatorios) {
        this.relatorios = relatorios;
    }

    /** RF46 + RN17: pontos da UC do fiscal logado. */
    @GetMapping("/colaborador/pontos")
    public List<PontoResponse> pontosDoColaborador(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return relatorios.pontosDoColaborador(usuario.getId());
    }

    /** RF46: solicitacoes aprovadas e reprovadas pelo colaborador logado. */
    @GetMapping("/colaborador/solicitacoes")
    public List<SolicitacaoRelatorioLinha> solicitacoesAvaliadas(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return relatorios.solicitacoesAvaliadasPor(usuario.getId());
    }

    /** RF55 + RN18. A rota /usuario/** ja e so do USUARIO no SecurityConfig. */
    @GetMapping("/usuario/solicitacoes")
    public RelatorioSolicitacoesResponse solicitacoesDoUsuario(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return relatorios.solicitacoesDoUsuario(usuario.getId(), usuario.getNome());
    }

    /** RF30 + RN24. A rota /administrador/** ja e so do ADMINISTRADOR no SecurityConfig. */
    @GetMapping("/administrador/hierarquia")
    public RelatorioHierarquicoResponse hierarquia(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return relatorios.hierarquia(usuario.getNome());
    }

    /** RF31 + RN24. */
    @GetMapping("/administrador/fiscais")
    public RelatorioFiscaisResponse fiscais(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return relatorios.fiscais(usuario.getNome());
    }
}