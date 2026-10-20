package br.ucsal.scmaf.cadastro.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.cadastro.domain.Coordenadoria;
import br.ucsal.scmaf.cadastro.domain.OrgaoAmbientalGestor;
import br.ucsal.scmaf.cadastro.domain.Responsavel;
import br.ucsal.scmaf.cadastro.dto.ContatoDTO;
import br.ucsal.scmaf.cadastro.dto.OrgaoGestorRequest;
import br.ucsal.scmaf.cadastro.dto.ResponsavelDTO;
import br.ucsal.scmaf.cadastro.repository.OrgaoGestorRepository;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.service.BaseService;

@Service
public class OrgaoGestorService extends BaseService<OrgaoAmbientalGestor> {

    private final OrgaoGestorRepository orgaoRepository;

    public OrgaoGestorService(OrgaoGestorRepository repository) {
        super(repository, "Órgão gestor");
        this.orgaoRepository = repository;
    }


    @Override
    protected void copiarDados(OrgaoAmbientalGestor origem, OrgaoAmbientalGestor destino) {
        destino.atualizarDados(origem.getSigla(), origem.getNome(),
                origem.getContato(), origem.getDiretorGeral());
    }

    @Override
    protected void validar(OrgaoAmbientalGestor oag, OrgaoAmbientalGestor existente) {
        boolean repetida = existente == null
                ? orgaoRepository.existsBySigla(oag.getSigla())
                : orgaoRepository.existsBySiglaAndIdNot(oag.getSigla(), existente.getId());
        if (repetida) {
            throw new RegraNegocioException(
                    "Já existe um órgão gestor com a sigla " + oag.getSigla() + ".");
        }
    }

    @Override
    protected Specification<OrgaoAmbientalGestor> especificacao(Map<String, String> filtro) {
        Specification<OrgaoAmbientalGestor> spec = super.especificacao(filtro); 
        String sigla = filtro.get("sigla");
        if (sigla != null) {
            String padrao = "%" + sigla.trim().toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("sigla")), padrao));
        }
        String nome = filtro.get("nome");
        if (nome != null) {
            String padrao = "%" + nome.trim().toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("nome")), padrao));
        }
        return spec;
    }


    @Transactional(readOnly = true)
    public List<Coordenadoria> listarCoordenadorias(Long oagId) {
        return new ArrayList<>(buscarPorId(oagId).getCoordenadorias());
    }

    @Transactional
    public Coordenadoria adicionarCoordenadoria(Long oagId, String nome, Responsavel nomeado) {
        OrgaoAmbientalGestor oag = buscarPorId(oagId);
        if (!oag.estaAtiva()) {
            throw new RegraNegocioException(
                    "Órgão gestor inativo não recebe coordenadoria nova.");
        }
        Coordenadoria coordenadoria = new Coordenadoria(nome, nomeado);
        oag.adicionarCoordenadoria(coordenadoria); 
        orgaoRepository.flush(); 
        return coordenadoria;
    }

    @Transactional
    public Coordenadoria alterarCoordenadoria(Long oagId, Long coordId,
                                              String nome, Responsavel nomeado) {
        OrgaoAmbientalGestor oag = buscarPorId(oagId);
        Coordenadoria coordenadoria = oag.alterarCoordenadoria(coordId, nome, nomeado);
        orgaoRepository.flush();
        return coordenadoria;
    }

    @Transactional
    public void removerCoordenadoria(Long oagId, Long coordId) {
        OrgaoAmbientalGestor oag = buscarPorId(oagId);
        oag.removerCoordenadoria(coordId);
        orgaoRepository.flush();
    }


    public OrgaoAmbientalGestor paraEntidade(OrgaoGestorRequest req) {
        return new OrgaoAmbientalGestor(req.sigla(), req.nome(),
                paraContato(req.contato()), paraResponsavel(req.diretorGeral()));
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