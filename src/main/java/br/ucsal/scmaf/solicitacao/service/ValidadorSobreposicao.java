package br.ucsal.scmaf.solicitacao.service;

import java.time.format.DateTimeFormatter;
import java.util.Collection;
import org.springframework.stereotype.Component;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.solicitacao.domain.JanelaUso;


@Component
public class ValidadorSobreposicao {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public void validar(JanelaUso nova, Collection<JanelaUso> aprovadasDoMesmoPonto) {
        for (JanelaUso aprovada : aprovadasDoMesmoPonto) {
            if (nova.conflitaCom(aprovada)){
                String mensagem = String.format("Conflito com reserva já aprovada em %s das %s às %s", aprovada.data().format(DATE_FORMATTER), aprovada.inicio().format(TIME_FORMATTER), aprovada.fim().format(TIME_FORMATTER));

                throw new RegraNegocioException(mensagem);
            }
        }

    }  

    
    
}
