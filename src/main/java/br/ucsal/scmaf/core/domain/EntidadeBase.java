package br.ucsal.scmaf.core.domain;

import java.time.LocalDateTime;
import java.util.Map;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

import br.ucsal.scmaf.acesso.domain.Usuario;

@MappedSuperclass
public abstract class EntidadeBase implements Inativavel, Auditavel {

	@Id
	private Long id;

	private LocalDateTime dataCadastro;

	@Enumerated(EnumType.STRING)
	private StatusCadastro status;

	private LocalDateTime atualizadoEm;

	private Usuario atualizadoPor;

	protected EntidadeBase() {
	}

	public Long getId() {
		return id;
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

	@Override
	public Map<String, Object> estadoAtual() {
		return null;
	}

	@Override
	public abstract void inativar(String motivo);
	
	@Override
	public void reativar() {
		status = StatusCadastro.ATIVO;
	}

	@Override
	public abstract boolean podeSerExcluida();
}
