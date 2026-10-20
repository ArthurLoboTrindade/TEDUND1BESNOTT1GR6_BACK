package br.ucsal.scmaf.cadastro.domain;

import java.util.Locale;
import java.util.Map;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.*;
import br.ucsal.scmaf.core.domain.Contato;

@Entity
@Table(name = "unidade_conservacao")
public class UnidadeConservacao extends EntidadeBase {

    @Column(nullable = false, length = 20)
    private String sigla;

    @Column(nullable = false, length = 150)
    private String nome;

    @Embedded
    private Contato contato;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "nome",     column = @Column(name = "gestor_nome", nullable = false, length = 150)),
        @AttributeOverride(name = "cargo",    column = @Column(name = "gestor_cargo", length = 100)),
        @AttributeOverride(name = "email",    column = @Column(name = "gestor_email", length = 120)),
        @AttributeOverride(name = "telefone", column = @Column(name = "gestor_telefone", length = 20))
    })
    private Responsavel gestor;

    @ManyToOne(optional = false)
    @JoinColumn(name = "oag_id", nullable = false)
    private OrgaoAmbientalGestor orgaoGestor;

    protected UnidadeConservacao() { }

    public UnidadeConservacao(String sigla, String nome, Contato contato,
                              Responsavel gestor, OrgaoAmbientalGestor orgaoGestor) {
        atualizarDados(sigla, nome, contato, gestor, orgaoGestor);
    }

    public void atualizarDados(String sigla, String nome, Contato contato,
                               Responsavel gestor, OrgaoAmbientalGestor orgaoGestor) {
        this.sigla = normalizarSigla(sigla);
        this.nome = nome;
        this.contato = contato;
        definirGestor(gestor);
        vincularAoOrgao(orgaoGestor);
    }

    public void definirGestor(Responsavel r) {
        if (r == null || r.getNome() == null || r.getNome().isBlank()) {
            throw new RegraNegocioException("A unidade de conservação deve ter um gestor.");
        }
        this.gestor = r;
    }

    public void vincularAoOrgao(OrgaoAmbientalGestor orgao) {
        if (orgao == null) {
            throw new RegraNegocioException("A unidade de conservação deve pertencer a um órgão gestor.");
        }
        this.orgaoGestor = orgao;
    }

    @Override
    public void inativar(String motivo) {
        if (!estaAtiva()) {
            throw new RegraNegocioException("A unidade de conservação já está inativa.");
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
        estado.put("sigla", sigla);
        estado.put("nome", nome);
        estado.put("email", contato == null ? null : contato.getEmail());
        estado.put("telefone", contato == null ? null : contato.getTelefone());
        estado.put("gestor", gestor == null ? null : gestor.getNome());
        estado.put("orgaoGestorId", orgaoGestor == null ? null : orgaoGestor.getId());
        return estado;
    }

    private static String normalizarSigla(String s) {
        return s == null ? null : s.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    public String getSigla() { return sigla; }
    public String getNome() { return nome; }
    public Contato getContato() { return contato; }
    public Responsavel getGestor() { return gestor; }
    public OrgaoAmbientalGestor getOrgaoGestor() { return orgaoGestor; }
}