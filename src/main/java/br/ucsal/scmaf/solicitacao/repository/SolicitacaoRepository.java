package br.ucsal.scmaf.solicitacao.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.ucsal.scmaf.solicitacao.domain.Solicitacao;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;

/** Consultas sobre as duas solicitacoes (uso e instalacao) de uma vez, para os relatorios. */
@Repository
public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {

    @EntityGraph(attributePaths = {"ponto", "solicitante"})
    @Query("SELECT s FROM Solicitacao s WHERE s.avaliador.id = :avaliadorId AND s.status IN :status "
            + "ORDER BY s.dataAvaliacao DESC")
    List<Solicitacao> avaliadasPor(@Param("avaliadorId") Long avaliadorId,
                                   @Param("status") Collection<StatusSolicitacao> status);

    /** RF55 + RN18: as solicitacoes (uso e instalacao) do usuario, em todos os status, da mais recente para a mais antiga. */
    @EntityGraph(attributePaths = {"ponto", "solicitante"})
    @Query("SELECT s FROM Solicitacao s WHERE s.solicitante.id = :solicitanteId ORDER BY s.dataSolicitacao DESC")
    List<Solicitacao> doSolicitante(@Param("solicitanteId") Long solicitanteId);
}