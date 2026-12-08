package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("EMERGENCIA")
public class AtendimentoEmergencia extends Atendimento {
    @Enumerated(EnumType.STRING)
    private PrioridadeEmergencia prioridade;
    @Enumerated(EnumType.STRING)
    @Column(name = "situacao_emergencia")
    private SituacaoEmergencia situacao = SituacaoEmergencia.AGUARDANDO_AVALIACAO;

    protected AtendimentoEmergencia() { }

    public AtendimentoEmergencia(Paciente paciente, ProfissionalSaude profissional, LocalDateTime dataHora,
                                 PrioridadeEmergencia prioridade) {
        super(paciente, profissional, dataHora);
        this.prioridade = prioridade;
        validarCondicoes();
    }

    @Override public void validarCondicoes() {
        if (prioridade == null) throw new IllegalArgumentException("Prioridade da emergência obrigatória");
    }

    public void mudarSituacao(SituacaoEmergencia nova, String observacoes) {
        boolean permitido = situacao == SituacaoEmergencia.AGUARDANDO_AVALIACAO
                && nova == SituacaoEmergencia.EM_ATENDIMENTO
                || situacao == SituacaoEmergencia.EM_ATENDIMENTO && nova == SituacaoEmergencia.CONCLUIDO;
        if (!permitido) throw new RegraNegocioException("Transição de emergência inválida");
        if (nova == SituacaoEmergencia.CONCLUIDO) registrarObservacoes(observacoes);
        situacao = nova;
    }

    public PrioridadeEmergencia getPrioridade() { return prioridade; }
    public SituacaoEmergencia getSituacao() { return situacao; }
}
