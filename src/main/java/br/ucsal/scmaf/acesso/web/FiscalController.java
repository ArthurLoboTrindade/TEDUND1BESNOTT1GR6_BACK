package br.ucsal.scmaf.acesso.web;

import java.util.List;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.dto.FiscalRequest;
import br.ucsal.scmaf.acesso.dto.FiscalResponse;
import br.ucsal.scmaf.acesso.dto.HistoricoStatusFiscalResponse;
import br.ucsal.scmaf.acesso.service.FiscalService;
import br.ucsal.scmaf.core.web.BaseController;

@RestController
@RequestMapping("/api/fiscais")
public class FiscalController extends BaseController<Fiscal, FiscalRequest, FiscalResponse> {

    private final FiscalService fiscais;
    private final PasswordEncoder encoder;

    public FiscalController(FiscalService fiscais, PasswordEncoder encoder) {
        super(fiscais);
        this.fiscais = fiscais;
        this.encoder = encoder;
    }

    /** RF21: o e-mail vira o login; o perfil e sempre COLABORADOR (QA-12). */
    @Override
    protected Fiscal toEntity(FiscalRequest r) {
        String login = r.email().trim();
        String hash = r.senhaInicial() == null ? null : encoder.encode(r.senhaInicial());   // RNF08
        Usuario usuario = new Usuario(login, hash, r.nome().trim(), new Contato(login, r.telefone()),
                Set.of(Perfil.COLABORADOR));
        return new Fiscal(usuario, r.matricula(), fiscais.unidadeConservacao(r.unidadeConservacaoId()));
    }

    @Override
    protected FiscalResponse toResponse(Fiscal fiscal) {
        return FiscalResponse.de(fiscal);
    }

    /** RF25 */
    @GetMapping("/{id}/historico")
    public List<HistoricoStatusFiscalResponse> historico(@PathVariable Long id) {
        return fiscais.historico(id);
    }
}