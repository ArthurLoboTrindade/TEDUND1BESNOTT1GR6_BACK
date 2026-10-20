package br.ucsal.scmaf.solicitacao.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;

@Repository
public interface SolicitacaoUsoRepository extends JpaRepository<SolicitacaoUso, Long> {

    List<SolicitacaoUso> findBySolicitante(Usuario solicitante);

    @Query("SELECT s FROM SolicitacaoUso s WHERE s.ponto.id = :pontoId AND s.dataUso = :dataUso AND s.status = 'APROVADA'")
    List<SolicitacaoUso> findConflitos(@Param("pontoId") Long pontoId, @Param("dataUso") LocalDate dataUso);
}
