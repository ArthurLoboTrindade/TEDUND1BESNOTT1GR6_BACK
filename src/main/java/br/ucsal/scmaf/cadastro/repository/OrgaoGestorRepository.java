package br.ucsal.scmaf.cadastro.repository;

import br.ucsal.scmaf.cadastro.domain.OrgaoAmbientalGestor;
import br.ucsal.scmaf.core.repository.BaseRepository;

public interface OrgaoGestorRepository extends BaseRepository<OrgaoAmbientalGestor> {

    boolean existsBySigla(String sigla);

    boolean existsBySiglaAndIdNot(String sigla, Long id);
}