package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class Encaminhamento {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(optional = false) @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;
    @ManyToOne(optional = false) @JoinColumn(name = "clinico_id", nullable = false)
    private ClinicoGeral clinico;
    @Column(nullable = false)
    private String especialidadeDestino;
    @Column(nullable = false)
    private String justificativa;
    @Column(nullable = false)
    private LocalDateTime dataHora;

    protected Encaminhamento() { }

    public Encaminhamento(Paciente paciente, ClinicoGeral clinico, String especialidadeDestino,
                          String justificativa, LocalDateTime dataHora) {
        if (paciente == null || clinico == null || dataHora == null)
            throw new IllegalArgumentException("Paciente, clínico geral e data/hora são obrigatórios");
        if (especialidadeDestino == null || especialidadeDestino.isBlank()
                || justificativa == null || justificativa.isBlank())
            throw new IllegalArgumentException("Especialidade de destino e justificativa são obrigatórias");
        this.paciente = paciente;
        this.clinico = clinico;
        this.especialidadeDestino = especialidadeDestino.trim();
        this.justificativa = justificativa.trim();
        this.dataHora = dataHora;
    }

    public UUID getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public ClinicoGeral getClinico() { return clinico; }
    public String getEspecialidadeDestino() { return especialidadeDestino; }
    public String getJustificativa() { return justificativa; }
    public LocalDateTime getDataHora() { return dataHora; }
}
