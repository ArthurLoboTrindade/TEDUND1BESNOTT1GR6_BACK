package br.ucsal.scmaf.core.domain;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@MappedSuperclass
public abstract class EntidadeBase implements Inativavel, Auditavel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "data_cadastro", nullable = false, updatable = false)
	private LocalDateTime dataCadastro;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private StatusCadastro status = StatusCadastro.ATIVO;

	@Column(name = "atualizado_em")
	private LocalDateTime atualizadoEm;

	@Column(name = "atualizado_por")
	private Long atualizadoPor;

	protected EntidadeBase() {
	}

	/** RN22: data de cadastro gerada pelo servidor, nunca pelo cliente. */
	@PrePersist
	protected void aoCriar() {
		this.dataCadastro = LocalDateTime.now();
		if (this.status == null) {
			this.status = StatusCadastro.ATIVO;
		}
	}

	@PreUpdate
	protected void aoAtualizar() {
		this.atualizadoEm = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public LocalDateTime getDataCadastro() {
		return dataCadastro;
	}

	public StatusCadastro getStatus() {
		return status;
	}

	public LocalDateTime getAtualizadoEm() {
		return atualizadoEm;
	}

	public Long getAtualizadoPor() {
		return atualizadoPor;
	}

	/** Registra o id do usuario responsavel pela ultima alteracao. */
	public void registrarAutor(Long usuarioId) {
		this.atualizadoPor = usuarioId;
	}

	/** Usado pelas subclasses ao implementar inativar(). */
	protected void definirStatus(StatusCadastro novo) {
		this.status = novo;
	}

	public boolean estaAtiva() {
		return status == StatusCadastro.ATIVO;
	}

	@Override
	public String nomeEntidade() {
		return getClass().getSimpleName();
	}

	@Override
	public String identificador() {
		return String.valueOf(id);
	}

	/** Nunca null: a auditoria consome este mapa. Subclasses podem sobrescrever e acrescentar campos. */
	@Override
	public Map<String, Object> estadoAtual() {
		Map<String, Object> estado = new LinkedHashMap<>();
		estado.put("id", id);
		estado.put("status", status);
		return estado;
	}

	@Override
	public abstract void inativar(String motivo);

	@Override
	public void reativar() {
		if (estaAtiva()) {
			throw new RegraNegocioException(nomeEntidade() + " ja esta ativo(a).");
		}
		this.status = StatusCadastro.ATIVO;
	}

	@Override
	public abstract boolean podeSerExcluida();
}
