package br.ucsal.scmaf.acesso.domain;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "fiscal")
public class Fiscal extends EntidadeBase {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(nullable = false, length = 30, unique = true)
    private String matricula;

    /** PROVISORIO: vira relacionamento com UnidadeConservacao no card da UC. */
    @Column(name = "unidade_conservacao_id")
    private Long unidadeConservacaoId;

    @OneToMany(mappedBy = "fiscal", cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @OrderBy("data DESC")
    private List<HistoricoStatusFiscal> historico = new ArrayList<>();

    protected Fiscal() {
    }

    public Fiscal(Usuario usuario, String matricula, Long unidadeConservacaoId) {
        this.usuario = usuario;
        this.matricula = matricula == null ? null : matricula.trim();
        this.unidadeConservacaoId = unidadeConservacaoId;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getMatricula() {
        return matricula;
    }

    public Long getUnidadeConservacaoId() {
        return unidadeConservacaoId;
    }

    public List<HistoricoStatusFiscal> getHistorico() {
        return Collections.unmodifiableList(historico);
    }

    /** matricula e UC mudam pela edicao; nome e telefone ficam no Usuario. */
    public void alterarDados(String matricula, Long unidadeConservacaoId) {
        this.matricula = matricula == null ? null : matricula.trim();
        this.unidadeConservacaoId = unidadeConservacaoId;
    }

    /** RF23 e RN08: motivo obrigatorio, gravado no historico junto com a descricao. */
    public void inativar(MotivoInativacaoFiscal motivo, String descricao, Long registradoPor) {
        if (motivo == null) {
            throw new RegraNegocioException("Informe o motivo da inativacao do fiscal.");
        }
        if (!estaAtiva()) {
            throw new RegraNegocioException("Fiscal ja esta inativo.");
        }
        definirStatus(StatusCadastro.INATIVO);
        historico.add(new HistoricoStatusFiscal(this, StatusCadastro.ATIVO, StatusCadastro.INATIVO,
                motivo, descricao, registradoPor));
    }

    /** RF24: a reativacao tambem entra no historico. */
    public void reativar(Long registradoPor) {
        super.reativar();
        historico.add(new HistoricoStatusFiscal(this, StatusCadastro.INATIVO, StatusCadastro.ATIVO,
                null, null, registradoPor));
    }

    /** Versao da interface Inativavel: converte o texto no enum e recusa motivo vazio ou invalido. */
    @Override
    public void inativar(String motivo) {
        inativar(converterMotivo(motivo), null, null);
    }

    /** Versao da interface Inativavel: reativa registrando no historico, sem autor. */
    @Override
    public void reativar() {
        reativar(null);
    }

    /** RN07: fiscal so e inativado (RF23), nunca excluido. */
    @Override
    public boolean podeSerExcluida() {
        return false;
    }

    @Override
    public Map<String, Object> estadoAtual() {
        Map<String, Object> estado = super.estadoAtual();
        estado.put("matricula", matricula);
        estado.put("usuarioId", usuario == null ? null : usuario.getId());
        estado.put("unidadeConservacaoId", unidadeConservacaoId);
        return estado;
    }

    public static MotivoInativacaoFiscal converterMotivo(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException("Informe o motivo da inativacao do fiscal.");
        }
        try {
            return MotivoInativacaoFiscal.valueOf(motivo.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException(
                    "Motivo invalido: " + motivo + ". Use AFASTAMENTO, DESLIGAMENTO, SUSPENSAO_CONTRATUAL ou OUTRO.");
        }
    }
}