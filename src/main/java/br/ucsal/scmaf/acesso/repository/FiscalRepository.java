package br.ucsal.scmaf.acesso.repository;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.core.repository.BaseRepository;

import java.util.Optional;

public interface FiscalRepository extends BaseRepository<Fiscal> {

    Optional<Fiscal> findByUsuarioId(Long usuarioId);
}
