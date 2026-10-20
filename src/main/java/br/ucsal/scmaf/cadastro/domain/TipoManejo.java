package br.ucsal.scmaf.cadastro.domain;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.Map;

@Entity
@Table(name = "tipo_manejo")
public class TipoManejo extends EntidadeBase {

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 500)
    private String descricao;

    protected TipoManejo() {
    }

    public TipoManejo(String nome, String descricao) {
        alterar(nome, descricao);
    }

    /** Nome sem espacos nas pontas; descricao em branco vira null. */
    public void alterar(String nome, String descricao) {
        this.nome = nome == null ? null : nome.trim();
        this.descricao = descricao == null || descricao.isBlank() ? null : descricao.trim();
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public void inativar(String motivo) {
        if (!estaAtiva()) {
            throw new RegraNegocioException("Tipo de manejo ja esta inativo.");
        }
        definirStatus(StatusCadastro.INATIVO);
    }

    @Override
    public boolean podeSerExcluida() {
        return true;
    }

    @Override
    public Map<String, Object> estadoAtual() {
        Map<String, Object> estado = super.estadoAtual();
        estado.put("nome", nome);
        estado.put("descricao", descricao);
        return estado;
    }
}
