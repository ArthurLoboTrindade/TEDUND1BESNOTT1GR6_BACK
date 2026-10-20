package br.ucsal.scmaf.cadastro.domain;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.*;

@Entity
@Table(name = "area_manejo")
public class AreaManejo extends EntidadeBase {

	@Column(nullable = false, length = 20)
	private String sigla;

	@Column(length = 500)
	private String descricao;

	@Embedded
	@AttributeOverrides({
			@AttributeOverride(name = "nome", column = @Column(name = "responsavel_nome", nullable = false, length = 150)),
			@AttributeOverride(name = "cargo", column = @Column(name = "responsavel_cargo", length = 100)),
			@AttributeOverride(name = "email", column = @Column(name = "responsavel_email", length = 120)),
			@AttributeOverride(name = "telefone", column = @Column(name = "responsavel_telefone", length = 20)) })
	private Responsavel responsavelTecnico;

	@ManyToOne(optional = false)
	@JoinColumn(name = "uc_id", nullable = false)
	private UnidadeConservacao unidadeConservacao;

	@ManyToMany
	@JoinTable(name = "area_manejo_tipo", joinColumns = @JoinColumn(name = "area_id"), inverseJoinColumns = @JoinColumn(name = "tipo_manejo_id"))
	private Set<TipoManejo> tiposManejo = new HashSet<>();

	protected AreaManejo() {
	}

	public AreaManejo(String sigla, String descricao, Responsavel responsavelTecnico,
			UnidadeConservacao unidadeConservacao, Set<TipoManejo> tipos) {
		atualizarDados(sigla, descricao, responsavelTecnico, unidadeConservacao, tipos);
	}

	public void atualizarDados(String sigla, String descricao, Responsavel responsavelTecnico,
			UnidadeConservacao unidadeConservacao, Set<TipoManejo> tipos) {
		this.sigla = normalizarSigla(sigla);
		this.descricao = descricao;
		definirResponsavelTecnico(responsavelTecnico);
		vincularUnidade(unidadeConservacao);
		substituirTipos(tipos);
	}

	public void definirResponsavelTecnico(Responsavel r) {
		if (r == null || r.getNome() == null || r.getNome().isBlank()) {
			throw new RegraNegocioException("A área de manejo deve ter um responsável técnico.");
		}
		this.responsavelTecnico = r;
	}

	public void vincularUnidade(UnidadeConservacao uc) {
		if (uc == null) {
			throw new RegraNegocioException("A área de manejo deve pertencer a uma unidade de conservação.");
		}
		this.unidadeConservacao = uc;
	}

	public void adicionarTipoManejo(TipoManejo tipo) {
		tiposManejo.add(Objects.requireNonNull(tipo));
	}

	public void removerTipoManejo(TipoManejo tipo) {
		if (tiposManejo.contains(tipo) && tiposManejo.size() == 1) {
			throw new RegraNegocioException("A área de manejo deve ter ao menos um tipo de manejo.");
		}
		tiposManejo.remove(tipo);
	}

	private void substituirTipos(Set<TipoManejo> novos) {
		if (novos == null || novos.isEmpty()) {
			throw new RegraNegocioException("A área de manejo deve ter ao menos um tipo de manejo.");
		}
		tiposManejo.retainAll(novos);
		tiposManejo.addAll(novos);
	}

	@Override
	public void inativar(String motivo) {
		if (!estaAtiva()) {
			throw new RegraNegocioException("A área de manejo já está inativa.");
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
		estado.put("descricao", descricao);
		estado.put("responsavelTecnico", responsavelTecnico == null ? null : responsavelTecnico.getNome());
		estado.put("unidadeConservacaoId", unidadeConservacao == null ? null : unidadeConservacao.getId());
		estado.put("tiposManejoIds",
				tiposManejo.stream().map(TipoManejo::getId).filter(Objects::nonNull).sorted().toList());
		return estado;
	}

	private static String normalizarSigla(String s) {
		return s == null ? null : s.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
	}

	public String getSigla() {
		return sigla;
	}

	public String getDescricao() {
		return descricao;
	}

	public Responsavel getResponsavelTecnico() {
		return responsavelTecnico;
	}

	public UnidadeConservacao getUnidadeConservacao() {
		return unidadeConservacao;
	}

	public Set<TipoManejo> getTiposManejo() {
		return tiposManejo;
	}
}