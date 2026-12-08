package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ESPECIALISTA")
public class MedicoEspecialista extends ProfissionalSaude {
    private String especialidade;

    protected MedicoEspecialista() { }

    public MedicoEspecialista(String nome, String registro, String telefone, String email, String especialidade) {
        super(nome, registro, telefone, email);
        alterarEspecialidade(especialidade);
    }

    public void alterarEspecialidade(String especialidade) {
        if (especialidade == null || especialidade.isBlank()) throw new IllegalArgumentException("Especialidade obrigatória");
        this.especialidade = especialidade.trim();
    }

    @Override public CategoriaProfissional getCategoria() { return CategoriaProfissional.ESPECIALISTA; }
    @Override public String getEspecialidade() { return especialidade; }
}
