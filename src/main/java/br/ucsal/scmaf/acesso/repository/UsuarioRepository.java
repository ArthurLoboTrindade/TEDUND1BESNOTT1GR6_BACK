package br.ucsal.scmaf.acesso.repository;

import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.core.repository.BaseRepository;

import java.util.Optional;

public interface UsuarioRepository extends BaseRepository<Usuario> {

    Optional<Usuario> findByLogin(String login);
    boolean existsByLoginIgnoreCase(String login);
}
