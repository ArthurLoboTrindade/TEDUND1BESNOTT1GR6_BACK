package br.ucsal.scmaf.cadastro.repository;

import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.core.repository.BaseRepository;

public interface UnidadeConservacaoRepository extends BaseRepository<UnidadeConservacao> {

    boolean existsBySigla(String sigla);

    boolean existsBySiglaAndIdNot(String sigla, Long id);
}