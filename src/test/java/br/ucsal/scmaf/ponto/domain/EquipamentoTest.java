package br.ucsal.scmaf.ponto.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.ucsal.scmaf.core.exception.RegraNegocioException;

class EquipamentoTest {
    @Test
    void criaComTipoEDescricao(){
        Equipamento camera = new Equipamento(TipoEquipamento.CAMERA, "Camera termina norte");

        assertThat(camera.getTipo()).isEqualTo(TipoEquipamento.CAMERA);
        assertThat(camera.getDescricao()).isEqualTo("Camera termina norte");
    }

    @Test
    void semTipoRecusa(){
        assertThatThrownBy(()-> new Equipamento(null, "Sem tipo")).isInstanceOf(RegraNegocioException.class).hasMessageContaining("Tipo do equipamento");
    }
}
