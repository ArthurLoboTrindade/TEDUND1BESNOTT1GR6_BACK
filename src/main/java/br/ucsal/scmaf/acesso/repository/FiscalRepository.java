package br.ucsal.scmaf.acesso.repository;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.core.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface FiscalRepository extends BaseRepository<Fiscal> {

    Optional<Fiscal> findByUsuarioId(Long usuarioId);
    boolean existsByMatriculaIgnoreCase(String matricula);

    boolean existsByMatriculaIgnoreCaseAndIdNot(String matricula, Long id);

    /** usuario e UC sao LAZY e o open-in-view esta desligado: a resposta precisa deles carregados. */
    @Override
    @EntityGraph(attributePaths = { "usuario", "unidadeConservacao" })
    Optional<Fiscal> findById(Long id);

    @Override
    @EntityGraph(attributePaths = { "usuario", "unidadeConservacao" })
    Page<Fiscal> findAll(Specification<Fiscal> spec, Pageable pageable);
    @EntityGraph(attributePaths = { "usuario", "unidadeConservacao" })
    List<Fiscal> findAllByOrderByMatriculaAsc();
}
