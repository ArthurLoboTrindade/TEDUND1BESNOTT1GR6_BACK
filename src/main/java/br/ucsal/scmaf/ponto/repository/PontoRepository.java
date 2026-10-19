package br.ucsal.scmaf.ponto.repository;

import br.ucsal.scmaf.core.repository.BaseRepository;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;

public interface PontoRepository extends BaseRepository<PontoMonitoramento> {

    /** RN21: sigla unica (no cadastro). */
    boolean existsBySiglaIgnoreCase(String sigla);

    /** RN21: sigla unica (na edicao, ignorando o proprio ponto). */
    boolean existsBySiglaIgnoreCaseAndIdNot(String sigla, Long id);
}