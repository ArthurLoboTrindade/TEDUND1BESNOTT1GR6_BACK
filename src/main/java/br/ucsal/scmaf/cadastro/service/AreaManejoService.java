package br.ucsal.scmaf.cadastro.service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.HashSet;
import java.util.stream.Collectors;


import br.ucsal.scmaf.cadastro.dto.AreaManejoRequest;
import br.ucsal.scmaf.cadastro.domain.Responsavel;
import br.ucsal.scmaf.cadastro.domain.AreaManejo;
import br.ucsal.scmaf.cadastro.domain.TipoManejo;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.cadastro.repository.AreaManejoRepository;
import br.ucsal.scmaf.cadastro.repository.TipoManejoRepository;
import br.ucsal.scmaf.cadastro.repository.UnidadeConservacaoRepository;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.service.BaseService;

@Service
public class AreaManejoService extends BaseService<AreaManejo> {

    private final AreaManejoRepository areaRepository;
    private final UnidadeConservacaoRepository ucRepository;
    private final TipoManejoRepository tipoRepository;

    public AreaManejoService(
            AreaManejoRepository areaRepository,
            UnidadeConservacaoRepository ucRepository,
            TipoManejoRepository tipoRepository) {

        super(areaRepository, "Área de manejo");
        this.areaRepository = areaRepository;
        this.ucRepository = ucRepository;
        this.tipoRepository = tipoRepository;
    }

    @Override
    protected void validar(AreaManejo entidade, AreaManejo existente) {
        String sigla = entidade.getSigla();

        boolean duplicada = existente == null
                ? areaRepository.existsBySigla(sigla)
                : areaRepository.existsBySiglaAndIdNot(
                        sigla, existente.getId());

        if (duplicada) {
            throw new RegraNegocioException(
                    "Já existe uma área de manejo com essa sigla.");
        }

        validarUnidade(entidade.getUnidadeConservacao());
        validarTipos(entidade.getTiposManejo());
    }

    private void validarUnidade(UnidadeConservacao unidade) {
        if (unidade == null || unidade.getId() == null) {
            throw new RegraNegocioException(
                    "A unidade de conservação é obrigatória.");
        }

        UnidadeConservacao cadastrada = ucRepository.findById(unidade.getId())
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Unidade de conservação",
                                unidade.getId()));

        if (!cadastrada.estaAtiva()) {
            throw new RegraNegocioException(
                    "Não é permitido vincular uma área a uma UC inativa.");
        }
    }

    private void validarTipos(Set<TipoManejo> tipos) {
        if (tipos == null || tipos.isEmpty()) {
            throw new RegraNegocioException(
                    "A área deve possuir ao menos um tipo de manejo.");
        }

        for (TipoManejo tipo : tipos) {
            if (tipo == null || tipo.getId() == null) {
                throw new RegraNegocioException(
                        "Todos os tipos de manejo devem ser informados.");
            }

            TipoManejo cadastrado = tipoRepository.findById(tipo.getId())
                    .orElseThrow(() ->
                            new RecursoNaoEncontradoException(
                                    "Tipo de manejo", tipo.getId()));

            if (!cadastrado.estaAtiva()) {
                throw new RegraNegocioException(
                        "Não é permitido vincular um tipo de manejo inativo.");
            }
        }
    }

    @Override
    protected void copiarDados(AreaManejo origem, AreaManejo destino) {
        destino.atualizarDados(
                origem.getSigla(),
                origem.getDescricao(),
                origem.getResponsavelTecnico(),
                origem.getUnidadeConservacao(),
                origem.getTiposManejo());
    }

    @Override
    protected Specification<AreaManejo> especificacao(
            Map<String, String> criterios) {

        Specification<AreaManejo> spec = super.especificacao(criterios);

        String ucId = criterios.get("unidadeConservacaoId");

        if (ucId != null && !ucId.isBlank()) {
            try {
                Long id = Long.valueOf(ucId.trim());
                spec = spec.and((root, query, cb) ->
                        cb.equal(
                                root.get("unidadeConservacao").get("id"),
                                id));
            } catch (NumberFormatException e) {
                throw new RegraNegocioException(
                        "O filtro unidadeConservacaoId deve ser numérico.");
            }
        }

        return spec;
    }

    @Override
    @Transactional(readOnly = true)
    public AreaManejo buscarPorId(Long id) {
        return super.buscarPorId(id);
    }

public AreaManejo converterRequest(AreaManejoRequest request) {

    UnidadeConservacao unidade = ucRepository
            .findById(request.unidadeConservacaoId())
            .orElseThrow(() ->
                    new RecursoNaoEncontradoException(
                            "Unidade de conservação",
                            request.unidadeConservacaoId()));

    Set<Long> idsTipos = request.tiposManejoIds();

    Set<TipoManejo> tipos = new HashSet<>(
            tipoRepository.findAllById(idsTipos));

    Set<Long> idsEncontrados = tipos.stream()
            .map(TipoManejo::getId)
            .collect(Collectors.toSet());

    if (!idsEncontrados.containsAll(idsTipos)) {
        Set<Long> ausentes = new HashSet<>(idsTipos);
        ausentes.removeAll(idsEncontrados);

        throw new RecursoNaoEncontradoException(
                "Tipo de manejo", ausentes.iterator().next());
    }

    AreaManejoRequest.ResponsavelRequest dadosResponsavel =
            request.responsavelTecnico();

    Responsavel responsavel = new Responsavel(
            dadosResponsavel.nome(),
            dadosResponsavel.cargo(),
            dadosResponsavel.email(),
            dadosResponsavel.telefone());

    return new AreaManejo(
            request.sigla(),
            request.descricao(),
            responsavel,
            unidade,
            tipos);
	}
}
