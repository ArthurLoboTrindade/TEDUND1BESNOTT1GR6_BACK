package br.ucsal.scmaf.ponto.repository;

import br.ucsal.scmaf.core.repository.BaseRepository;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PontoRepository extends BaseRepository<PontoMonitoramento> {

    /** RN21: sigla unica (no cadastro). */
    boolean existsBySiglaIgnoreCase(String sigla);

    /** RN21: sigla unica (na edicao, ignorando o proprio ponto). */
    boolean existsBySiglaIgnoreCaseAndIdNot(String sigla, Long id);

    /** RF46 + RN17: pontos de uma UC, por sigla. @Query explicita: o getUnidadeConservacaoId() confunde a consulta pelo nome. */
    @Query("SELECT p FROM PontoMonitoramento p WHERE p.unidadeConservacao.id = :ucId ORDER BY p.sigla")
    List<PontoMonitoramento> daUnidadeConservacao(@Param("ucId") Long ucId);
}