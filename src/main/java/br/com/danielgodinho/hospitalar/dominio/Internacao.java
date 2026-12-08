package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;
import java.util.UUID;

@Entity
public class Internacao {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(optional = false) @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;
    @ManyToOne(optional = false) @JoinColumn(name = "profissional_id", nullable = false)
    private ProfissionalSaude profissional;
    @ManyToOne(optional = false) @JoinColumn(name = "quarto_id", nullable = false)
    private Quarto quarto;
    @Column(nullable = false)
    private LocalDate dataEntrada;
    @Column(nullable = false)
    private LocalDate dataPrevistaAlta;
    private LocalDate dataEfetivaAlta;
    @Column(length = 3000)
    private String observacoes;

    protected Internacao() { }

    public Internacao(Paciente paciente, ProfissionalSaude profissional, Quarto quarto,
                     LocalDate entrada, LocalDate previsao, String observacoes) {
        if (paciente == null || profissional == null || quarto == null || entrada == null || previsao == null)
            throw new IllegalArgumentException("Dados da internação obrigatórios");
        if (previsao.isBefore(entrada)) throw new IllegalArgumentException("Previsão de alta anterior à entrada");
        this.paciente = paciente;
        this.profissional = profissional;
        this.quarto = quarto;
        this.dataEntrada = entrada;
        this.dataPrevistaAlta = previsao;
        this.observacoes = observacoes;
    }

    public void darAlta(LocalDate data) {
        if (dataEfetivaAlta != null) throw new RegraNegocioException("Internação já encerrada");
        if (data == null || data.isBefore(dataEntrada)) throw new IllegalArgumentException("Alta deve ser igual ou posterior à entrada");
        this.dataEfetivaAlta = data;
    }

    public void atualizarObservacoes(String texto) {
        if (dataEfetivaAlta != null) throw new RegraNegocioException("Internação encerrada não pode ser alterada");
        this.observacoes = texto;
    }

    public boolean emAndamento() { return dataEfetivaAlta == null; }
    public UUID getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public ProfissionalSaude getProfissional() { return profissional; }
    public Quarto getQuarto() { return quarto; }
    public LocalDate getDataEntrada() { return dataEntrada; }
    public LocalDate getDataPrevistaAlta() { return dataPrevistaAlta; }
    public LocalDate getDataEfetivaAlta() { return dataEfetivaAlta; }
    public String getObservacoes() { return observacoes; }
}
