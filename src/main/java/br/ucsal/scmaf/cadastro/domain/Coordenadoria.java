package br.ucsal.scmaf.cadastro.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "coordenadoria")
public class Coordenadoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "oag_id", nullable = false)
    private OrgaoAmbientalGestor oag;

    @Column(nullable = false, length = 150)
    private String nome;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "nome",     column = @Column(name = "nomeado_nome", length = 150)),
        @AttributeOverride(name = "cargo",    column = @Column(name = "nomeado_cargo", length = 100)),
        @AttributeOverride(name = "email",    column = @Column(name = "nomeado_email", length = 120)),
        @AttributeOverride(name = "telefone", column = @Column(name = "nomeado_telefone", length = 20))
    })
    private Responsavel nomeado;

    protected Coordenadoria() {
    
    }

    public Coordenadoria(String nome, Responsavel nomeado) {
        this.nome = nome;
        this.nomeado = nomeado;
    }

    public void renomear(String nome) { this.nome = nome; }
    public void alterarNomeado(Responsavel r) { this.nomeado = r; }

    public Long getId() { return id; }
    public OrgaoAmbientalGestor getOag() { return oag; }
    public String getNome() { return nome; }
    public Responsavel getNomeado() { return nomeado; }

    void setOag(OrgaoAmbientalGestor oag) { this.oag = oag; }
}