package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("CIRURGIA")
public class ProcedimentoCirurgico extends Atendimento {
    private String descricao;
    @jakarta.persistence.ManyToOne
    private SalaCirurgica sala;
    private LocalDateTime dataHoraFim;
    private String tipoCirurgia;
    @Column(length = 3000)
    private String observacoesPreOperatorias;
    @Column(length = 3000)
    private String observacoesPosOperatorias;
    private LocalDateTime dataHoraEfetiva;
    @Enumerated(EnumType.STRING)
    @Column(name = "situacao_cirurgia")
    private SituacaoCirurgia situacao = SituacaoCirurgia.AGENDADO;

    protected ProcedimentoCirurgico() { }

    public ProcedimentoCirurgico(Paciente paciente, ProfissionalSaude profissional, LocalDateTime dataHoraPrevista,
                                 String descricao, String tipoCirurgia, String observacoesPreOperatorias) {
        super(paciente, profissional, dataHoraPrevista);
        this.descricao = descricao;
        this.tipoCirurgia = tipoCirurgia;
        this.observacoesPreOperatorias = observacoesPreOperatorias;
        validarCondicoes();
    }

    public void reservarSala(SalaCirurgica sala, LocalDateTime fim) {
        if (sala == null || fim == null || !fim.isAfter(getDataHora()))
            throw new IllegalArgumentException("Sala e horário final posterior ao início são obrigatórios");
        this.sala = sala;
        this.dataHoraFim = fim;
    }

    public SalaCirurgica getSala() { return sala; }
    public LocalDateTime getDataHoraFim() { return dataHoraFim == null ? getDataHora().plusHours(1) : dataHoraFim; }

    @Override public void validarCondicoes() {
        if (!(getProfissional() instanceof Cirurgiao))
            throw new ProfissionalIncompativelException("Procedimento exige cirurgião responsável");
        if (descricao == null || descricao.isBlank() || tipoCirurgia == null || tipoCirurgia.isBlank())
            throw new IllegalArgumentException("Descrição e tipo de cirurgia são obrigatórios");
    }

    public void iniciar(LocalDateTime quando) {
        if (situacao != SituacaoCirurgia.AGENDADO || quando == null)
            throw new RegraNegocioException("Somente cirurgia agendada pode ser iniciada, com data/hora efetiva");
        this.dataHoraEfetiva = quando;
        this.situacao = SituacaoCirurgia.EM_ANDAMENTO;
    }

    public void concluir(String observacoesPosOperatorias) {
        if (situacao != SituacaoCirurgia.EM_ANDAMENTO)
            throw new RegraNegocioException("Cirurgia precisa ser iniciada antes de ser concluída");
        this.observacoesPosOperatorias = observacoesPosOperatorias;
        this.situacao = SituacaoCirurgia.CONCLUIDO;
    }

    public void cancelar() {
        if (situacao != SituacaoCirurgia.AGENDADO)
            throw new RegraNegocioException("Somente cirurgia ainda agendada pode ser cancelada");
        this.situacao = SituacaoCirurgia.CANCELADO;
    }

    public boolean ocupaAgenda() { return situacao == SituacaoCirurgia.AGENDADO || situacao == SituacaoCirurgia.EM_ANDAMENTO; }
    public String getDescricao() { return descricao; }
    public String getTipoCirurgia() { return tipoCirurgia; }
    public String getObservacoesPreOperatorias() { return observacoesPreOperatorias; }
    public String getObservacoesPosOperatorias() { return observacoesPosOperatorias; }
    public LocalDateTime getDataHoraEfetiva() { return dataHoraEfetiva; }
    public SituacaoCirurgia getSituacao() { return situacao; }
}
