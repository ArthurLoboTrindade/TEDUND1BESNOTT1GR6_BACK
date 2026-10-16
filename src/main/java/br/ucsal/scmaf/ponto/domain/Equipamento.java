package br.ucsal.scmaf.ponto.domain;

import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Equipamento instalado num ponto (camera, sensor, estacao meteorologica...).
 *
 * Composicao (ERS C.5): so existe dentro de um PontoMonitoramento. Quem
 * guarda a ligacao e o ponto (@OneToMany com a coluna ponto_id), por isso
 * esta classe nao conhece o ponto.
 *
 * RF34 / RN16: obrigatorio para torre de observacao e posto de fiscalizacao.
 */


@Entity
@Table (name = "equipamento")
public class Equipamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated (EnumType.STRING)
    @Column (nullable = false, length = 30)
    private TipoEquipamento tipo;

    @Column (length = 255)
    private String descricao;

    protected Equipamento(){}

    public Equipamento(TipoEquipamento tipo, String descricao){
        if(tipo == null){
            throw new RegraNegocioException("Tipo do equipamento é obrigatório");
        }
        this.tipo = tipo;
        this.descricao = descricao;
    }

    public Long getId() {
		return id;
	}

	public TipoEquipamento getTipo() {
		return tipo;
	}

	public String getDescricao() {
		return descricao;
	}
}
