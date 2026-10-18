package br.ucsal.scmaf.cadastro.service;

import br.ucsal.scmaf.cadastro.domain.TipoManejo;
import br.ucsal.scmaf.cadastro.repository.TipoManejoRepository;
import br.ucsal.scmaf.core.service.BaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TipoManejoService extends BaseService<TipoManejo> {

    public TipoManejoService(TipoManejoRepository repositorio) {
        super(repositorio, "Tipo de manejo");
    }

    @Override
    protected void copiarDados(TipoManejo origem, TipoManejo destino) {
        destino.alterar(origem.getNome(), origem.getDescricao());
    }

    @Override
    protected Specification<TipoManejo> especificacao(Map<String, String> criterios) {
        Specification<TipoManejo> base = super.especificacao(criterios);
        String nome = criterios.get("nome");
        if (nome == null || nome.isBlank()) {
            return base;
        }
        String padrao = "%" + nome.trim().toLowerCase() + "%";
        return base.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), padrao));
    }
}
