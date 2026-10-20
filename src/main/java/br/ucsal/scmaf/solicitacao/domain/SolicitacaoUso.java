package br.ucsal.scmaf.solicitacao.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import jakarta.persistence.*;

@Entity
@Table(name = "solicitacao_uso")
@PrimaryKeyJoinColumn(name = "id")
public class SolicitacaoUso extends Solicitacao {

   @Column(name = "data_uso", nullable = false)
    private LocalDate dataUso;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fim", nullable = false)
    private LocalTime horaFim;

    @Column(name = "data_liberacao")
    private LocalDateTime dataLiberacao;

    protected SolicitacaoUso() {
        super();

    }
public SolicitacaoUso(PontoMonitoramento ponto, Usuario solicitante, LocalDate dataUso, LocalTime horaInicio, LocalTime horaFim) {
        super(ponto, solicitante);

        JanelaUso janela = new JanelaUso(dataUso, horaInicio, horaFim);
        
        this.dataUso = janela.data();
        this.horaInicio = janela.inicio();
        this.horaFim = janela.fim();
    
        

        if (janela.estaNoPassado(LocalDateTime.now())) {
               throw new RegraNegocioException("Não é possível solicitar uso para uma data e hora no passado.");
           }
    }

    public JanelaUso getJanelaUso() {
        return new JanelaUso(this.dataUso, this.horaInicio, this.horaFim);
    }

    public long duracaoEmMinutos() {
        return getJanelaUso().duracaoEmMinutos();
    }

    public boolean conflitaCom(SolicitacaoUso outra) {
        if (outra == null || !getPonto().getId().equals(outra.getPonto().getId())) {
            return false;
        }
        return getJanelaUso().conflitaCom(outra.getJanelaUso());
    }
public LocalDate getDataUso() { 
    return dataUso; 
}
    public void setDataUso(LocalDate dataUso) { 
        this.dataUso = dataUso; 

    }
    public LocalTime getHoraInicio() { 
        return horaInicio; 
    }
    public void setHoraInicio(LocalTime horaInicio){ 
        this.horaInicio = horaInicio; 
    }
    
    public LocalTime getHoraFim() {
         return horaFim;
         }
    
    public void setHoraFim(LocalTime horaFim) { 
        this.horaFim = horaFim; 
    }

    public LocalDateTime getDataLiberacao() { 
        return dataLiberacao; 
    }

    public void setDataLiberacao(LocalDateTime dataLiberacao) { 
        this.dataLiberacao = dataLiberacao; 
    }
}