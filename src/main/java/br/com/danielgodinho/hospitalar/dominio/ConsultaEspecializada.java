package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("ESPECIALIZADA")
public class ConsultaEspecializada extends Consulta {
    private String especialidadeSolicitada;

    protected ConsultaEspecializada() { }

    public ConsultaEspecializada(Paciente paciente, ProfissionalSaude profissional, LocalDateTime dataHora,
                                 String motivo, String especialidadeSolicitada) {
        super(paciente, profissional, dataHora, motivo);
        this.especialidadeSolicitada = especialidadeSolicitada;
        validarCondicoes();
    }

    @Override public void validarCondicoes() {
        if (especialidadeSolicitada == null || especialidadeSolicitada.isBlank())
            throw new IllegalArgumentException("Especialidade solicitada obrigatória");
        if (!(getProfissional() instanceof MedicoEspecialista medico)
                || !medico.getEspecialidade().equalsIgnoreCase(especialidadeSolicitada.trim()))
            throw new ProfissionalIncompativelException("Especialidade do profissional incompatível com o atendimento");
    }

    @Override public TipoConsulta getTipo() { return TipoConsulta.ESPECIALIZADA; }
    @Override public String getEspecialidadeSolicitada() { return especialidadeSolicitada; }
}
