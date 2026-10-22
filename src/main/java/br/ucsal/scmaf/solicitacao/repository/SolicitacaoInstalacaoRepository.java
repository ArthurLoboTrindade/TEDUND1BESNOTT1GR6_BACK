package br.ucsal.scmaf.solicitacao.repository;

import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolicitacaoInstalacaoRepository extends JpaRepository<SolicitacaoInstalacao, Long> {

    List<SolicitacaoInstalacao> findBySolicitanteId(Long solicitanteId);
    boolean existsByPontoId(Long pontoId);
}