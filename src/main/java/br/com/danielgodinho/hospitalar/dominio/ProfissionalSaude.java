package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "categoria")
public abstract class ProfissionalSaude {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false, unique = true)
    private String registroProfissional;
    private String telefone;
    private String email;

    protected ProfissionalSaude() { }

    protected ProfissionalSaude(String nome, String registro, String telefone, String email) {
        atualizar(nome, registro, telefone, email);
    }

    public void atualizar(String nome, String registro, String telefone, String email) {
        this.nome = nome;
        this.registroProfissional = registro;
        this.telefone = telefone;
        this.email = email;
    }

    public abstract CategoriaProfissional getCategoria();
    public abstract String getEspecialidade();
    public String getAreaCirurgica() { return null; }
    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getRegistroProfissional() { return registroProfissional; }
    public String getTelefone() { return telefone; }
    public String getEmail() { return email; }
}
