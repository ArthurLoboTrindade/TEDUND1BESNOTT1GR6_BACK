package br.ucsal.scmaf.ponto.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Ponto de monitoramento: local fisico de uma UC (trilha, torre, viveiro, posto).
 *
 * Regras que moram aqui (nao dependem do banco):
 *   RN09  nasce DISPONIVEL
 *   RN16  torre e posto exigem equipamentos e softwares (RF34)
 *   RF36  inativar com motivo (MANUTENCAO, AREA_EMBARGADA, RECUPERACAO_AMBIENTAL, OUTRO)
 *   RN11  so ponto ativo e disponivel pode ser reservado
 *   RN13  reservar deixa INDISPONIVEL; liberar devolve DISPONIVEL
 *
 * Disponibilidade (livre agora?) e separada do status ATIVO/INATIVO (existe no sistema?).
 *
 * RN06: pertence a exatamente uma UC (FK e NOT NULL na V9).
 * RN17 e RN20 (UC do fiscal logado, UC ativa) ficam no PontoService.
 */
@Entity
@Table(name = "ponto")
public class PontoMonitoramento extends EntidadeBase {

    @Column(nullable = false, length = 20, unique = true)
    private String sigla;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoPonto tipo;

    @Column(length = 500)
    private String descricao;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "valor", column = @Column(name = "capacidade")),
            @AttributeOverride(name = "unidade", column = @Column(name = "unidade_capacidade"))
    })
    private Capacidade capacidade;

    @Embedded
    private Coordenadas coordenadas;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_disponibilidade", nullable = false, length = 15)
    private StatusDisponibilidade disponibilidade = StatusDisponibilidade.DISPONIVEL;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_inativacao", length = 30)
    private MotivoInativacaoPonto motivoInativacao;

    /** RN06. LAZY: o PontoService carrega dentro da transacao. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uc_id", nullable = false)
    private UnidadeConservacao unidadeConservacao;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ponto_id", nullable = false)
    private List<Equipamento> equipamentos = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ponto_id", nullable = false)
    private List<SoftwareMonitoramento> softwares = new ArrayList<>();

    protected PontoMonitoramento() {
    }

    public PontoMonitoramento(String sigla, String nome, TipoPonto tipo, String descricao,
            Capacidade capacidade, Coordenadas coordenadas,
            List<Equipamento> equipamentos, List<SoftwareMonitoramento> softwares) {
        atualizarDados(sigla, nome, tipo, descricao, capacidade, coordenadas, equipamentos, softwares);
    }

    /** RF35: editar. Usado tambem pelo construtor, para as regras valerem nos dois casos. */
    public void atualizarDados(String sigla, String nome, TipoPonto tipo, String descricao,
            Capacidade capacidade, Coordenadas coordenadas,
            List<Equipamento> equipamentos, List<SoftwareMonitoramento> softwares) {
        if (tipo == null) {
            throw new RegraNegocioException("Tipo do ponto e obrigatorio.");
        }
        List<Equipamento> novosEquipamentos = equipamentos == null ? List.of() : equipamentos;
        List<SoftwareMonitoramento> novosSoftwares = softwares == null ? List.of() : softwares;
        if (tipo.exigeEquipamentos() && (novosEquipamentos.isEmpty() || novosSoftwares.isEmpty())) {
            throw new RegraNegocioException(
                    "Torre de observacao e posto de fiscalizacao exigem ao menos um equipamento e um software (RN16).");
        }
        this.sigla = sigla;
        this.nome = nome;
        this.tipo = tipo;
        this.descricao = descricao;
        this.capacidade = capacidade;
        this.coordenadas = coordenadas;
        // clear + addAll (e nao trocar a lista): o Hibernate acompanha esta mesma lista
        // e o orphanRemoval apaga do banco os itens que sairam.
        this.equipamentos.clear();
        this.equipamentos.addAll(novosEquipamentos);
        this.softwares.clear();
        this.softwares.addAll(novosSoftwares);
    }

    /** RN06: o ponto sempre pertence a uma UC. */
    public void vincularUnidade(UnidadeConservacao unidade) {
        if (unidade == null) {
            throw new RegraNegocioException("O ponto deve pertencer a uma unidade de conservacao (RN06).");
        }
        this.unidadeConservacao = unidade;
    }

    public boolean exigeEquipamentos() {
        return tipo.exigeEquipamentos();
    }

    /** RN11: so ponto ativo e disponivel pode ter solicitacao aprovada. */
    public boolean estaDisponivel() {
        return estaAtiva() && disponibilidade == StatusDisponibilidade.DISPONIVEL;
    }

    /** RN13: chamado pela frente D ao aprovar uma solicitacao de uso. */
    public void reservar() {
        if (!estaDisponivel()) {
            throw new RegraNegocioException("Ponto inativo ou indisponivel nao pode ser reservado.");
        }
        this.disponibilidade = StatusDisponibilidade.INDISPONIVEL;
    }

    /** RN13: chamado pela frente D ao confirmar a liberacao do ponto. */
    public void liberar() {
        if (disponibilidade == StatusDisponibilidade.DISPONIVEL) {
            throw new RegraNegocioException("Ponto ja esta disponivel.");
        }
        this.disponibilidade = StatusDisponibilidade.DISPONIVEL;
    }

    /** RF44: a frente D chama ao concluir uma instalacao. */
    public void adicionarSoftware(SoftwareMonitoramento software) {
        if (software == null) {
            throw new RegraNegocioException("Software obrigatorio.");
        }
        this.softwares.add(software);
    }

    public void adicionarEquipamento(Equipamento equipamento) {
        if (equipamento == null) {
            throw new RegraNegocioException("Equipamento obrigatorio.");
        }
        this.equipamentos.add(equipamento);
    }

    /** RF36: o motivo chega como texto (InativacaoRequest) e precisa ser um dos 4 do enum. */
    @Override
    public void inativar(String motivo) {
        if (!estaAtiva()) {
            throw new RegraNegocioException("Ponto ja esta inativo.");
        }
        this.motivoInativacao = converterMotivo(motivo);
        definirStatus(StatusCadastro.INATIVO);
    }

    private static MotivoInativacaoPonto converterMotivo(String motivo) {
        try {
            return MotivoInativacaoPonto.valueOf(motivo == null ? "" : motivo.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException(
                    "Motivo de inativacao invalido. Use MANUTENCAO, AREA_EMBARGADA, RECUPERACAO_AMBIENTAL ou OUTRO.");
        }
    }

    @Override
    public void reativar() {
        super.reativar();
        this.motivoInativacao = null;
    }

    /**
     * RN07 / RF37: o historico do ponto sao as solicitacoes. Como a consulta precisa do banco,
     * a verificacao fica no PontoService.excluir; aqui nao ha regra propria.
     */
    @Override
    public boolean podeSerExcluida() {
        return true;
    }

    /** Para a auditoria (frente E): acrescenta os campos do ponto ao estado base. */
    @Override
    public Map<String, Object> estadoAtual() {
        Map<String, Object> estado = super.estadoAtual();
        estado.put("sigla", sigla);
        estado.put("nome", nome);
        estado.put("tipo", tipo);
        estado.put("disponibilidade", disponibilidade);
        estado.put("motivoInativacao", motivoInativacao);
        estado.put("unidadeConservacaoId", getUnidadeConservacaoId());
        return estado;
    }

    public String getSigla() {
        return sigla;
    }

    public String getNome() {
        return nome;
    }

    public TipoPonto getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Capacidade getCapacidade() {
        return capacidade;
    }

    public Coordenadas getCoordenadas() {
        return coordenadas;
    }

    public StatusDisponibilidade getDisponibilidade() {
        return disponibilidade;
    }

    public MotivoInativacaoPonto getMotivoInativacao() {
        return motivoInativacao;
    }

    public List<Equipamento> getEquipamentos() {
        return List.copyOf(equipamentos);
    }

    public UnidadeConservacao getUnidadeConservacao() {
        return unidadeConservacao;
    }

    /** O id vem da propria referencia: nao carrega a UC. */
    public Long getUnidadeConservacaoId() {
        return unidadeConservacao == null ? null : unidadeConservacao.getId();
    }

    public List<SoftwareMonitoramento> getSoftwares() {
        return List.copyOf(softwares);
    }
}