package br.ucsal.scmaf.acesso.web;

import br.ucsal.scmaf.acesso.domain.Contato;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.dto.UsuarioRequest;
import br.ucsal.scmaf.acesso.dto.UsuarioResponse;
import br.ucsal.scmaf.acesso.service.UsuarioService;
import br.ucsal.scmaf.core.web.BaseController;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController extends BaseController<Usuario, UsuarioRequest, UsuarioResponse> {

    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioService service, PasswordEncoder encoder) {
        super(service);
        this.encoder = encoder;
    }

    @Override
    protected Usuario toEntity(UsuarioRequest r) {
        String login = r.login().trim();
        String hash = r.senhaInicial() == null ? null : encoder.encode(r.senhaInicial());   // RNF08
        return new Usuario(login, hash, r.nome().trim(), new Contato(login, r.telefone()), r.perfis());
    }

    @Override
    protected UsuarioResponse toResponse(Usuario entidade) {
        return UsuarioResponse.de(entidade);
    }
}
