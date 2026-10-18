package br.ucsal.scmaf.core.service;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Transactional
public abstract class BaseService<T extends EntidadeBase> {

    protected final BaseRepository<T> repository;
    private final String nomeEntidade;

    protected BaseService(BaseRepository<T> repository, String nomeEntidade) {
        this.repository = repository;
        this.nomeEntidade = nomeEntidade;
    }

    protected abstract void copiarDados(T origem, T destino);

    protected void validar(T entidade, T existente) {
    }

    protected Specification<T> especificacao(Map<String, String> filtro) {
        String status = filtro.get("status");
        if (status == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        StatusCadastro valor;
        try {
            valor = StatusCadastro.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Status inválido: " + status);
        }
        return (root, query, cb) -> cb.equal(root.get("status"), valor);
    }

    @Transactional(readOnly = true)
    public Page<T> listar(Map<String, String> filtro, Pageable pageable) {
        Map<String, String> limpo = new HashMap<>();
        filtro.forEach((chave, valor) -> {
            boolean paginacao = Set.of("page", "size", "sort").contains(chave);
            boolean vazio = valor == null || valor.isBlank();
            if (!paginacao && !vazio) {
                limpo.put(chave, valor);
            }
        });
        return repository.findAll(especificacao(limpo), pageable);
    }

    @Transactional(readOnly = true)
    public T buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(nomeEntidade, id));
    }

    public T criar(T entidade) {
        validar(entidade, null);
        return repository.saveAndFlush(entidade); 
    }

    public T atualizar(Long id, T entidade) {
        T existente = buscarPorId(id);
        validar(entidade, existente);
        copiarDados(entidade, existente);
        return repository.saveAndFlush(existente);
    }

    @Transactional
    public void inativar(Long id, String motivo, String descricao) {
        T entidade = buscarPorId(id);
        aoInativar(entidade, motivo, descricao);
        repository.save(entidade);
    }

    protected void aoInativar(T entidade, String motivo, String descricao) {
        entidade.inativar(motivo);
    }

    @Transactional
    public void reativar(Long id) {
        T entidade = buscarPorId(id);
        aoReativar(entidade);
        repository.save(entidade);
    }

    protected void aoReativar(T entidade) {
        entidade.reativar(); 
    }

    public void excluir(Long id) {
        T entidade = buscarPorId(id);
        if (!entidade.podeSerExcluida()) { 
            throw new RegraNegocioException(
                "Registro possui histórico vinculado e não pode ser excluído. "
                + "Utilize a inativação.");
        }
        repository.delete(entidade);
        repository.flush();
    }
}