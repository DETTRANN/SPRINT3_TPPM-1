package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;
import java.util.UUID;

@Entity
public class Paciente {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false, unique = true, length = 14)
    private String cpf;
    @Column(nullable = false)
    private LocalDate dataNascimento;
    private String telefone;
    private String endereco;
    private String email;

    protected Paciente() { }

    public Paciente(String nome, String cpf, LocalDate dataNascimento, String telefone, String endereco, String email) {
        atualizar(nome, cpf, dataNascimento, telefone, endereco, email);
    }

    public void atualizar(String nome, String cpf, LocalDate nascimento, String telefone, String endereco, String email) {
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = nascimento;
        this.telefone = telefone;
        this.endereco = endereco;
        this.email = email;
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getCpf() { return cpf; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public String getTelefone() { return telefone; }
    public String getEndereco() { return endereco; }
    public String getEmail() { return email; }
}
