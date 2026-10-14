package br.ucsal.scmaf.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BaseService<T, ID, F> {

    Page<T> listar(F filtro, Pageable pageable);

    T buscarPorId(ID id);

    T criar(T entidade);

    T atualizar(ID id, T entidade);

    void inativar(ID id, String motivo, String descricao);

    void reativar(ID id);

    void excluir(ID id);
}
