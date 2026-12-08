package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CIRURGIAO")
public class Cirurgiao extends ProfissionalSaude {
    private String areaCirurgica;

    protected Cirurgiao() { }

    public Cirurgiao(String nome, String registro, String telefone, String email, String areaCirurgica) {
        super(nome, registro, telefone, email);
        alterarAreaCirurgica(areaCirurgica);
    }

    public void alterarAreaCirurgica(String areaCirurgica) {
        if (areaCirurgica == null || areaCirurgica.isBlank()) throw new IllegalArgumentException("Área cirúrgica obrigatória");
        this.areaCirurgica = areaCirurgica.trim();
    }

    @Override public CategoriaProfissional getCategoria() { return CategoriaProfissional.CIRURGIAO; }
    @Override public String getEspecialidade() { return "Cirurgia"; }
    @Override public String getAreaCirurgica() { return areaCirurgica; }
}
