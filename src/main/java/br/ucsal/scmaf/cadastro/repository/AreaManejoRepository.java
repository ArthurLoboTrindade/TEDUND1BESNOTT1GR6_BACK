package br.ucsal.scmaf.cadastro.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import br.ucsal.scmaf.cadastro.domain.AreaManejo;
import br.ucsal.scmaf.core.repository.BaseRepository;

public interface AreaManejoRepository extends BaseRepository<AreaManejo> {

    boolean existsBySigla(String sigla);

    boolean existsBySiglaAndIdNot(String sigla, Long id);

    @Override
    @EntityGraph(attributePaths = "tiposManejo")
    Optional<AreaManejo> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "tiposManejo")
    Page<AreaManejo> findAll(
            Specification<AreaManejo> especificacao,
            Pageable pageable);
    @EntityGraph(attributePaths = "tiposManejo")
    List<AreaManejo> findAllByOrderBySiglaAsc();
}
