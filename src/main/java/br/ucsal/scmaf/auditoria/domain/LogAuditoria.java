package br.ucsal.scmaf.auditoria.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Table(name = "log_auditoria")
@Immutable
public class LogAuditoria {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "data_hora", nullable = false)
	private LocalDateTime dataHora;

	@Column(name = "usuario_id")
	private Long usuarioId;

	@Column(name = "ip")
	private String ip;

	@Enumerated(EnumType.STRING)
	@Column(name = "acao")
	private AcaoAuditoria acao;

	@Column(name = "entidade")
	private String entidade;

	@Column(name = "entidade_id")
	private String entidadeId;

	@Column(name = "valor_anterior", columnDefinition = "TEXT")
	private String valorAnterior;

	@Column(name = "valor_novo", columnDefinition = "TEXT")
	private String valorNovo;

	protected LogAuditoria() {
	}

	public LogAuditoria(LocalDateTime dataHora, Long usuarioId, String ip, AcaoAuditoria acao, String entidade,
			String entidadeId, String valorAnterior, String valorNovo) {

		this.dataHora = dataHora;
		this.usuarioId = usuarioId;
		this.ip = ip;
		this.acao = acao;
		this.entidade = entidade;
		this.entidadeId = entidadeId;
		this.valorAnterior = valorAnterior;
		this.valorNovo = valorNovo;
	}

	public Long getId() {
		return id;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public String getIp() {
		return ip;
	}

	public AcaoAuditoria getAcao() {
		return acao;
	}

	public String getEntidade() {
		return entidade;
	}

	public String getEntidadeId() {
		return entidadeId;
	}

	public String getValorAnterior() {
		return valorAnterior;
	}

	public String getValorNovo() {
		return valorNovo;
	}
}