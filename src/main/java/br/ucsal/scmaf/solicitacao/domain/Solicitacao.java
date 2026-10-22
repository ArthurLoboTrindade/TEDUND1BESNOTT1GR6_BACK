package br.ucsal.scmaf.solicitacao.domain;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.core.domain.Auditavel;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table (name = "solicitacao")
@Inheritance (strategy = jakarta.persistence.InheritanceType.JOINED)
public abstract class Solicitacao implements Auditavel {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;

    @Column(name = "data_solicitacao", nullable = false, updatable = false)
    private LocalDateTime dataSolicitacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacao status;

    @Column(columnDefinition = "TEXT")
    private String justificativa;

    @Column(name = "data_avaliacao")
    private LocalDateTime dataAvaliacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Usuario solicitante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avaliador_id")
    private Usuario avaliador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ponto_id", nullable = false)
    private PontoMonitoramento ponto;


    protected Solicitacao() {
    }


    public Solicitacao(PontoMonitoramento ponto, Usuario solicitante) {
        validarPonto(ponto);
        if (solicitante == null) {
            throw new RegraNegocioException("O solicitante é obrigatório.");
        }
        this.ponto = ponto;
        this.solicitante = solicitante;
        this.dataSolicitacao = LocalDateTime.now(); // RN22: data do servidor
        this.status = StatusSolicitacao.PENDENTE;
    }



    protected static void validarPonto(PontoMonitoramento ponto) {
        if (ponto == null) {
            throw new RegraNegocioException("O ponto de monitoramento é obrigatório.");
        }
        if (!ponto.estaAtiva()) { // RN20: ponto inativo não recebe solicitação
            throw new RegraNegocioException("Ponto de monitoramento inativo não pode receber solicitações.");
        }
    }

    public boolean estaPendente() {
        return StatusSolicitacao.PENDENTE.equals(this.status);
    }

    public boolean podeSerEditada() {
        return estaPendente(); // RN19
    }

    public void cancelar() {
        if (!this.status.podeIrPara(StatusSolicitacao.CANCELADA)) {
            throw new RegraNegocioException("Apenas solicitações em estado PENDENTE podem ser canceladas.");
        }
        this.status = StatusSolicitacao.CANCELADA;
    }

    /** RF40: aprovacao pelo colaborador. As regras do ponto (RN11, RN12, RN13) ficam no service. */
    public void aprovar(Usuario avaliador) {
        verificarTransicao(StatusSolicitacao.APROVADA, "Apenas solicitações em estado PENDENTE podem ser aprovadas.");
        registrarAvaliacao(StatusSolicitacao.APROVADA, avaliador);
    }

    /** RF41 + RN14: reprovar exige justificativa. */
    public void reprovar(Usuario avaliador, String justificativa) {
        verificarTransicao(StatusSolicitacao.REPROVADA, "Apenas solicitações em estado PENDENTE podem ser reprovadas.");
        if (justificativa == null || justificativa.isBlank()) {
            throw new RegraNegocioException("A justificativa da reprovação é obrigatória.");
        }
        registrarAvaliacao(StatusSolicitacao.REPROVADA, avaliador);
        this.justificativa = justificativa.trim();
    }

    protected void verificarTransicao(StatusSolicitacao novo, String mensagem) {
        if (!this.status.podeIrPara(novo)) {
            throw new RegraNegocioException(mensagem);
        }
    }

    protected void mudarStatus(StatusSolicitacao novo) {
        this.status = novo;
    }

    private void registrarAvaliacao(StatusSolicitacao novo, Usuario avaliador) {
        if (avaliador == null) {
            throw new RegraNegocioException("O avaliador é obrigatório.");
        }
        this.status = novo;
        this.avaliador = avaliador;
        this.dataAvaliacao = LocalDateTime.now();
    }

    @Override
    public String nomeEntidade() {
        return getClass().getSimpleName();
    }

    @Override
    public String identificador() {
        return String.valueOf(id);
    }

    @Override
    public Map<String, Object> estadoAtual() {
        Map<String, Object> estado = new LinkedHashMap<>();
        estado.put("id", id);
        estado.put("status", status);
        estado.put("pontoId", ponto == null ? null : ponto.getId());
        estado.put("solicitanteId", solicitante == null ? null : solicitante.getId());
        estado.put("avaliadorId", avaliador == null ? null : avaliador.getId());
        estado.put("justificativa", justificativa);
        estado.put("dataAvaliacao", dataAvaliacao);
        return estado;
    }

    public Long getId() { return id; }
    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public StatusSolicitacao getStatus() { return status; }
    public String getJustificativa() { return justificativa; }
    public LocalDateTime getDataAvaliacao() { return dataAvaliacao; }
    public Usuario getSolicitante() { return solicitante; }
    public Usuario getAvaliador() { return avaliador; }
    public PontoMonitoramento getPonto() { return ponto; }
    protected void setPonto(PontoMonitoramento ponto) { this.ponto = ponto; }
}
