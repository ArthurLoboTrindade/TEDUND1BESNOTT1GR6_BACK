package br.ucsal.scmaf.solicitacao.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.DadosSoftware;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/**
 * Pedido de instalacao de equipamentos e softwares num ponto (RF52-RF54).
 */
@Entity
@Table(name = "solicitacao_instalacao")
@PrimaryKeyJoinColumn(name = "id")
public class SolicitacaoInstalacao extends Solicitacao {

    @ElementCollection
    @CollectionTable(name = "solicitacao_instalacao_equipamento", joinColumns = @JoinColumn(name = "solicitacao_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private Set<TipoEquipamento> equipamentos = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "solicitacao_instalacao_software", joinColumns = @JoinColumn(name = "solicitacao_id"))
    private List<DadosSoftware> softwares = new ArrayList<>();

    @Column(name = "data_instalacao")
    private LocalDateTime dataInstalacao;

    protected SolicitacaoInstalacao() {
        super();
    }

    public SolicitacaoInstalacao(PontoMonitoramento ponto, Usuario solicitante,
                                 Set<TipoEquipamento> equipamentos, List<DadosSoftware> softwares) {
        super(ponto, solicitante); // RN20 e RN22 na superclasse
        definirConteudo(equipamentos, softwares);
    }

    /** RF53 + RN19: so edita enquanto PENDENTE, com as mesmas regras da criacao. */
    public void alterar(PontoMonitoramento ponto, Set<TipoEquipamento> equipamentos, List<DadosSoftware> softwares) {
        if (!podeSerEditada()) {
            throw new RegraNegocioException("Apenas solicitações em estado PENDENTE podem ser editadas.");
        }
        validarPonto(ponto);
        definirConteudo(equipamentos, softwares);
        setPonto(ponto);
    }

    private void definirConteudo(Set<TipoEquipamento> novosEquipamentos, List<DadosSoftware> novosSoftwares) {
        Set<TipoEquipamento> eq = novosEquipamentos == null ? new HashSet<>() : new HashSet<>(novosEquipamentos);
        List<DadosSoftware> sw = novosSoftwares == null ? new ArrayList<>() : new ArrayList<>(novosSoftwares);
        if (eq.isEmpty() && sw.isEmpty()) {
            throw new RegraNegocioException("Informe ao menos um equipamento ou um software (QA-04).");
        }
        if (eq.contains(null)) {
            throw new RegraNegocioException("Tipo de equipamento inválido.");
        }
        sw.forEach(SolicitacaoInstalacao::validarSoftware);

        equipamentos.clear();
        equipamentos.addAll(eq);
        softwares.clear();
        softwares.addAll(sw);
    }

    private static void validarSoftware(DadosSoftware software) {
        if (software == null || software.getNome() == null || software.getNome().isBlank()) {
            throw new RegraNegocioException("Informe o nome do software.");
        }
        if (software.getTipoLicenca() == null) {
            throw new RegraNegocioException("Informe o tipo de licença do software.");
        }
        String url = software.getUrlDownload() == null ? "" : software.getUrlDownload().trim().toLowerCase();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new RegraNegocioException("URL de download deve começar com http:// ou https:// (RNF15).");
        }
    }

    @Override
    public Map<String, Object> estadoAtual() {
        Map<String, Object> estado = super.estadoAtual();
        estado.put("equipamentos", equipamentos.stream().map(Enum::name).sorted().toList());
        estado.put("softwares", softwares.stream().map(DadosSoftware::getNome).toList());
        estado.put("dataInstalacao", dataInstalacao);
        return estado;
    }

    public Set<TipoEquipamento> getEquipamentos() { return Set.copyOf(equipamentos); }
    public List<DadosSoftware> getSoftwares() { return List.copyOf(softwares); }
    public LocalDateTime getDataInstalacao() { return dataInstalacao; }
}