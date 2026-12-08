package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("CLINICO_GERAL")
public class ClinicoGeral extends ProfissionalSaude {
    protected ClinicoGeral() { }

    public ClinicoGeral(String nome, String registro, String telefone, String email) {
        super(nome, registro, telefone, email);
    }

    @Override public CategoriaProfissional getCategoria() { return CategoriaProfissional.CLINICO_GERAL; }
    @Override public String getEspecialidade() { return "Clínica Geral"; }

    public Encaminhamento encaminhar(Paciente paciente, String especialidadeDestino, String justificativa,
                                     LocalDateTime dataHora) {
        return new Encaminhamento(paciente, this, especialidadeDestino, justificativa, dataHora);
    }
}
