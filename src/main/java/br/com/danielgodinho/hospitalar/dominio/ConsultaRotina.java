package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("ROTINA")
public class ConsultaRotina extends Consulta {
    protected ConsultaRotina() { }

    public ConsultaRotina(Paciente paciente, ProfissionalSaude profissional, LocalDateTime dataHora, String motivo) {
        super(paciente, profissional, dataHora, motivo);
        validarCondicoes();
    }

    @Override public void validarCondicoes() {
        if (!(getProfissional() instanceof ClinicoGeral))
            throw new ProfissionalIncompativelException("Consulta de rotina exige clínico geral");
    }

    @Override public TipoConsulta getTipo() { return TipoConsulta.ROTINA; }
}
