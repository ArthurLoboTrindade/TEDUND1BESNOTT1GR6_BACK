package br.ucsal.scmaf.relatorio.web;

import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import br.ucsal.scmaf.relatorio.dto.RelatorioFiscaisResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioHierarquicoResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioPontosResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioSolicitacoesResponse;
import br.ucsal.scmaf.relatorio.service.RelatorioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService relatorios;

    public RelatorioController(RelatorioService relatorios) {
        this.relatorios = relatorios;
    }

    /** RF46 + RN17 + RN24: pontos da UC do fiscal logado. */
    @GetMapping("/colaborador/pontos")
    public RelatorioPontosResponse pontosDoColaborador(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return relatorios.pontosDoColaborador(usuario.getId(), usuario.getNome());
    }

    /** RF46 + RN24: solicitacoes aprovadas e reprovadas pelo colaborador logado. */
    @GetMapping("/colaborador/solicitacoes")
    public RelatorioSolicitacoesResponse solicitacoesAvaliadas(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return relatorios.solicitacoesAvaliadasPor(usuario.getId(), usuario.getNome());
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