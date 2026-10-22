package br.ucsal.scmaf.solicitacao.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;

@Repository
public interface SolicitacaoUsoRepository extends JpaRepository<SolicitacaoUso, Long> {

    List<SolicitacaoUso> findBySolicitanteId(Long solicitanteId);

    @EntityGraph(attributePaths = {"ponto", "solicitante"})
    @Query("SELECT s FROM SolicitacaoUso s WHERE s.status = :status "
            + "AND s.ponto.unidadeConservacao.id = :unidadeConservacaoId ORDER BY s.dataSolicitacao")
    List<SolicitacaoUso> findByStatusAndPontoUnidadeConservacaoIdOrderByDataSolicitacaoAsc(
            @Param("status") StatusSolicitacao status, @Param("unidadeConservacaoId") Long unidadeConservacaoId);

    @Query("SELECT s FROM SolicitacaoUso s WHERE s.ponto.id = :pontoId AND s.dataUso = :dataUso AND s.status = :status")
    List<SolicitacaoUso> findConflitos(@Param("pontoId") Long pontoId,
                                       @Param("dataUso") LocalDate dataUso,
                                       @Param("status") StatusSolicitacao status);

    /** RN07 / RF37: o ponto tem historico (qualquer solicitacao)? Usado pelo PontoService. */
    boolean existsByPontoId(Long pontoId);

    /** QA-13: reserva aprovada do ponto de uma data em diante? Usado pelo PontoService. */
    boolean existsByPontoIdAndStatusAndDataUsoGreaterThanEqual(Long pontoId, StatusSolicitacao status, LocalDate data);
}