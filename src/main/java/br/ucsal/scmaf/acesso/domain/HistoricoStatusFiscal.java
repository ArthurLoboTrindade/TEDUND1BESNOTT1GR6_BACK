package br.ucsal.scmaf.acesso.domain;

import br.ucsal.scmaf.core.domain.StatusCadastro;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Immutable
@Table(name = "historico_status_fiscal")
public class HistoricoStatusFiscal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fiscal_id", nullable = false)
    private Fiscal fiscal;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior", nullable = false, length = 10)
    private StatusCadastro statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_novo", nullable = false, length = 10)
    private StatusCadastro statusNovo;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private MotivoInativacaoFiscal motivo;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    /** RNF23: data gerada no servidor. */
    @Column(nullable = false)
    private LocalDateTime data;

    @Column(name = "registrado_por")
    private Long registradoPor;

    protected HistoricoStatusFiscal() {
    }

    HistoricoStatusFiscal(Fiscal fiscal, StatusCadastro statusAnterior, StatusCadastro statusNovo,
                          MotivoInativacaoFiscal motivo, String descricao, Long registradoPor) {
        this.fiscal = fiscal;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.motivo = motivo;
        this.descricao = descricao == null || descricao.isBlank() ? null : descricao.trim();
        this.data = LocalDateTime.now();
        this.registradoPor = registradoPor;
    }

    public Long getId() {
        return id;
    }

    public StatusCadastro getStatusAnterior() {
        return statusAnterior;
    }

    public StatusCadastro getStatusNovo() {
        return statusNovo;
    }

    public MotivoInativacaoFiscal getMotivo() {
        return motivo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getData() {
        return data;
    }

    public Long getRegistradoPor() {
        return registradoPor;
    }
}
