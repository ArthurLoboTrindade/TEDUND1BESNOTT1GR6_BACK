package br.ucsal.scmaf.solicitacao.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;

@Repository
public interface SolicitacaoInstalacaoRepository extends JpaRepository<SolicitacaoInstalacao, Long> {

    List<SolicitacaoInstalacao> findBySolicitanteId(Long solicitanteId);

    boolean existsByPontoId(Long pontoId);

    /**
     * RF42/RF44 + RN17: pedidos de um status nos pontos de uma UC, do mais antigo para o mais novo.
     * Consulta explicita: o nome derivado confundiria com o getUnidadeConservacaoId() do ponto.
     */
    @EntityGraph(attributePaths = {"ponto", "solicitante"})
    @Query("SELECT s FROM SolicitacaoInstalacao s WHERE s.status = :status "
            + "AND s.ponto.unidadeConservacao.id = :unidadeConservacaoId ORDER BY s.dataSolicitacao")
    List<SolicitacaoInstalacao> buscarPorStatusDaUc(@Param("status") StatusSolicitacao status,
            @Param("unidadeConservacaoId") Long unidadeConservacaoId);
}