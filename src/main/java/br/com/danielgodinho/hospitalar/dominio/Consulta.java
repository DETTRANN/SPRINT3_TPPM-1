package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;
import java.util.EnumSet;

@Entity
public abstract class Consulta extends Atendimento {
    private String motivo;
    @Enumerated(EnumType.STRING)
    @Column(name = "situacao_consulta")
    private SituacaoConsulta situacao = SituacaoConsulta.AGENDADA;

    protected Consulta() { }

    protected Consulta(Paciente paciente, ProfissionalSaude profissional, LocalDateTime dataHora, String motivo) {
        super(paciente, profissional, dataHora);
        if (motivo == null || motivo.isBlank()) throw new IllegalArgumentException("Motivo da consulta obrigatório");
        this.motivo = motivo.trim();
    }

    public void mudarSituacao(SituacaoConsulta nova, String observacoes) {
        if (nova == null || nova == situacao || !destinosPermitidos().contains(nova))
            throw new RegraNegocioException("Transição inválida de " + situacao + " para " + nova);
        if (nova == SituacaoConsulta.CONCLUIDA && observacoes != null) registrarObservacoes(observacoes);
        this.situacao = nova;
    }

    private EnumSet<SituacaoConsulta> destinosPermitidos() {
        return switch (situacao) {
            case AGENDADA -> EnumSet.of(SituacaoConsulta.CONFIRMADA, SituacaoConsulta.EM_ATENDIMENTO,
                    SituacaoConsulta.CANCELADA, SituacaoConsulta.NAO_COMPARECEU);
            case CONFIRMADA -> EnumSet.of(SituacaoConsulta.EM_ATENDIMENTO, SituacaoConsulta.CANCELADA,
                    SituacaoConsulta.NAO_COMPARECEU);
            case EM_ATENDIMENTO -> EnumSet.of(SituacaoConsulta.CONCLUIDA);
            case CONCLUIDA, CANCELADA, NAO_COMPARECEU -> EnumSet.noneOf(SituacaoConsulta.class);
        };
    }

    public void atualizarObservacoes(String texto) {
        if (situacao != SituacaoConsulta.CONCLUIDA)
            throw new RegraNegocioException("Observações finais somente após a consulta concluída");
        registrarObservacoes(texto);
    }

    public boolean ocupaAgenda() {
        return situacao == SituacaoConsulta.AGENDADA || situacao == SituacaoConsulta.CONFIRMADA
                || situacao == SituacaoConsulta.EM_ATENDIMENTO;
    }

    public abstract TipoConsulta getTipo();
    public String getEspecialidadeSolicitada() { return null; }
    public String getMotivo() { return motivo; }
    public SituacaoConsulta getSituacao() { return situacao; }
}
