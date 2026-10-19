package br.ucsal.scmaf.cadastro.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "oag")
public class OrgaoAmbientalGestor extends EntidadeBase {

    @Column(nullable = false, length = 20)
    private String sigla;

    @Column(nullable = false, length = 150)
    private String nome;

    @Embedded
    private Contato contato;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "nome",     column = @Column(name = "diretor_nome", nullable = false, length = 150)),
        @AttributeOverride(name = "cargo",    column = @Column(name = "diretor_cargo", length = 100)),
        @AttributeOverride(name = "email",    column = @Column(name = "diretor_email", length = 120)),
        @AttributeOverride(name = "telefone", column = @Column(name = "diretor_telefone", length = 20))
    })
    private Responsavel diretorGeral;

    @OneToMany(mappedBy = "oag", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Coordenadoria> coordenadorias = new ArrayList<>();

    protected OrgaoAmbientalGestor() {
    }

    public OrgaoAmbientalGestor(String sigla, String nome, Contato contato, Responsavel diretorGeral) {
        this.sigla = normalizarSigla(sigla);
        this.nome = nome;
        this.contato = contato;
        definirDiretorGeral(diretorGeral);
    }

    public void definirDiretorGeral(Responsavel r) {
        if (r == null || r.getNome() == null || r.getNome().isBlank()) {
            throw new RegraNegocioException("O órgão gestor deve ter um diretor-geral.");
        }
        this.diretorGeral = r;
    }

    public void adicionarCoordenadoria(Coordenadoria c) {
        boolean repetida = coordenadorias.stream()
            .anyMatch(x -> x.getNome().equalsIgnoreCase(c.getNome()));
        if (repetida) {
            throw new RegraNegocioException("Já existe uma coordenadoria com o nome " + c.getNome() + ".");
        }
        c.setOag(this);
        coordenadorias.add(c);
    }

    @Override
    public void inativar(String motivo) {
        if (!estaAtiva()) {
            throw new RegraNegocioException("O órgão gestor já está inativo.");
        }
        definirStatus(StatusCadastro.INATIVO);
    }

    @Override
    public boolean podeSerExcluida() {
        return true;
    }

    @Override
    public Map<String, Object> estadoAtual() {
        return Map.of(
            "sigla", String.valueOf(sigla),
            "nome", String.valueOf(nome),
            "diretorGeral", diretorGeral == null ? "" : String.valueOf(diretorGeral.getNome()));
    }

    private static String normalizarSigla(String s) {
        return s == null ? null : s.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    public String getSigla() { return sigla; }
    public String getNome() { return nome; }
    public Contato getContato() { return contato; }
    public Responsavel getDiretorGeral() { return diretorGeral; }
    public List<Coordenadoria> getCoordenadorias() { return coordenadorias; }
}