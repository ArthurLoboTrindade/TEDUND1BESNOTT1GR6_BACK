package br.ucsal.scmaf.cadastro.service;

import java.util.Map;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.cadastro.domain.OrgaoAmbientalGestor;
import br.ucsal.scmaf.cadastro.domain.Responsavel;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.cadastro.dto.ContatoDTO;
import br.ucsal.scmaf.cadastro.dto.ResponsavelDTO;
import br.ucsal.scmaf.cadastro.dto.UnidadeConservacaoRequest;
import br.ucsal.scmaf.cadastro.repository.OrgaoGestorRepository;
import br.ucsal.scmaf.cadastro.repository.UnidadeConservacaoRepository;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.service.BaseService;

@Service
public class UnidadeConservacaoService extends BaseService<UnidadeConservacao> {

	private final UnidadeConservacaoRepository ucRepository;
	private final OrgaoGestorRepository orgaoRepository;

	public UnidadeConservacaoService(UnidadeConservacaoRepository ucRepository, OrgaoGestorRepository orgaoRepository) {
		super(ucRepository, "Unidade de conservação");
		this.ucRepository = ucRepository;
		this.orgaoRepository = orgaoRepository;
	}

	@Override
	protected void copiarDados(UnidadeConservacao origem, UnidadeConservacao destino) {
		destino.atualizarDados(origem.getSigla(), origem.getNome(), origem.getContato(), origem.getGestor(),
				origem.getOrgaoGestor());
	}

	@Override
	protected void validar(UnidadeConservacao uc, UnidadeConservacao existente) {
		boolean repetida = existente == null ? ucRepository.existsBySigla(uc.getSigla())
				: ucRepository.existsBySiglaAndIdNot(uc.getSigla(), existente.getId());
		if (repetida) {
			throw new RegraNegocioException("Já existe uma unidade de conservação com a sigla " + uc.getSigla() + ".");
		}

		boolean mudouOrgao = existente == null
				|| !existente.getOrgaoGestor().getId().equals(uc.getOrgaoGestor().getId());
		if (mudouOrgao && !uc.getOrgaoGestor().estaAtiva()) {
			throw new RegraNegocioException("Não é possível vincular a UC a um órgão gestor inativo.");
		}
	}

	@Override
	protected Specification<UnidadeConservacao> especificacao(Map<String, String> filtro) {
		Specification<UnidadeConservacao> spec = super.especificacao(filtro);

		String nome = filtro.get("nome");
		if (nome != null) {
			String padrao = "%" + nome.trim().toLowerCase() + "%";
			spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("nome")), padrao));
		}

		String oag = filtro.get("orgaoGestorId");
		if (oag != null) {
			Long id;
			try {
				id = Long.valueOf(oag.trim());
			} catch (NumberFormatException e) {
				throw new RegraNegocioException("orgaoGestorId inválido: " + oag);
			}
			spec = spec.and((root, q, cb) -> cb.equal(root.get("orgaoGestor").get("id"), id));
		}
		return spec;
	}

	@Transactional(readOnly = true)
	public UnidadeConservacao paraEntidade(UnidadeConservacaoRequest req) {
		OrgaoAmbientalGestor orgao = orgaoRepository.findById(req.orgaoGestorId())
				.orElseThrow(() -> new RecursoNaoEncontradoException("Órgão gestor", req.orgaoGestorId()));
		return new UnidadeConservacao(req.sigla(), req.nome(), paraContato(req.contato()),
				paraResponsavel(req.gestor()), orgao);
	}

	public Contato paraContato(ContatoDTO dto) {
		return dto == null ? null : new Contato(dto.email(), dto.telefone());
	}

	public Responsavel paraResponsavel(ResponsavelDTO dto) {
		if (dto == null) {
			return null;
		}
		return new Responsavel(dto.nome(), dto.cargo(), dto.email(), dto.telefone());
	}
}