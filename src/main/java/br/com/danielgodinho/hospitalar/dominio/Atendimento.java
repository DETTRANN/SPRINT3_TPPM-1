package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "modalidade")
public abstract class Atendimento {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;
    @ManyToOne(optional = false)
    @JoinColumn(name = "profissional_id", nullable = false)
    private ProfissionalSaude profissional;
    @Column(nullable = false)
    private LocalDateTime dataHora;
    @Column(length = 3000)
    private String observacoes;

    protected Atendimento() { }

    protected Atendimento(Paciente paciente, ProfissionalSaude profissional, LocalDateTime dataHora) {
        if (paciente == null || profissional == null || dataHora == null)
            throw new IllegalArgumentException("Paciente, profissional e data/hora são obrigatórios");
        this.paciente = paciente;
        this.profissional = profissional;
        this.dataHora = dataHora;
    }

    public abstract void validarCondicoes();

    protected void registrarObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public UUID getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public ProfissionalSaude getProfissional() { return profissional; }
    public LocalDateTime getDataHora() { return dataHora; }
    public String getObservacoes() { return observacoes; }
}
