package br.ucsal.scmaf.relatorio.service;

import br.ucsal.scmaf.ponto.dto.PontoResponse;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RelatorioService {

    private final PontoRepository pontos;

    public RelatorioService(PontoRepository pontos) {
        this.pontos = pontos;
    }

    /**
     * RF46 (parte dos pontos): todos os pontos cadastrados, ativos e inativos, por sigla.
     * PENDENTE RN17: so os pontos da UC do colaborador, quando o fiscal tiver UC (#29).
     */
    public List<PontoResponse> pontosDoColaborador() {
        return pontos.findAll(Sort.by("sigla")).stream()
                .map(PontoResponse::de)
                .toList();
    }
}
