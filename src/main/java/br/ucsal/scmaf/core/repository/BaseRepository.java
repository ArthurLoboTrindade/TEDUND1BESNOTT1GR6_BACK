package br.ucsal.scmaf.core.repository;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseRepository<T extends EntidadeBase>
        extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
}