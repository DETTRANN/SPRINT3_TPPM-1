package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.dominio.*;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

public final class ApiMapper {
    private ApiMapper() { }

    public static PacienteSaida paciente(Paciente p) {
        return new PacienteSaida(p.getId(), p.getNome(), p.getCpf(), p.getDataNascimento(),
                p.getTelefone(), p.getEndereco(), p.getEmail());
    }

    public static ProfissionalSaida profissional(ProfissionalSaude p) {
        return new ProfissionalSaida(p.getId(), p.getNome(), p.getRegistroProfissional(),
                p.getTelefone(), p.getEmail(), p.getCategoria(), p.getEspecialidade(), p.getAreaCirurgica());
    }

    public static EncaminhamentoSaida encaminhamento(Encaminhamento e) {
        return new EncaminhamentoSaida(e.getId(), e.getPaciente().getId(), e.getClinico().getId(),
                e.getEspecialidadeDestino(), e.getJustificativa(), e.getDataHora());
    }

    public static QuartoSaida quarto(Quarto q, long ocupacao) {
        return new QuartoSaida(q.getId(), q.getNumero(), q.getAndar(), q.getCapacidadeMaxima(),
                q.getTipo(), ocupacao, q.vagasLivres(ocupacao), q.situacao(ocupacao));
    }

    public static ConsultaSaida consulta(Consulta c) {
        return new ConsultaSaida(c.getId(), c.getPaciente().getId(), c.getProfissional().getId(),
                c.getDataHora(), c.getTipo(), c.getMotivo(), c.getEspecialidadeSolicitada(),
                c.getSituacao(), c.getObservacoes());
    }

    public static EmergenciaSaida emergencia(AtendimentoEmergencia e) {
        return new EmergenciaSaida(e.getId(), e.getPaciente().getId(), e.getProfissional().getId(),
                e.getDataHora(), e.getPrioridade(), e.getSituacao(), e.getObservacoes());
    }

    public static CirurgiaSaida cirurgia(ProcedimentoCirurgico c) {
        return new CirurgiaSaida(c.getId(), c.getPaciente().getId(), c.getProfissional().getId(),
                c.getDataHora(), c.getDataHoraEfetiva(), c.getDescricao(), c.getTipoCirurgia(),
                c.getObservacoesPreOperatorias(), c.getObservacoesPosOperatorias(), c.getSituacao(),
                c.getSala() == null ? null : c.getSala().getId(), c.getDataHoraFim());
    }

    public static InternacaoSaida internacao(Internacao i) {
        return new InternacaoSaida(i.getId(), i.getPaciente().getId(), i.getProfissional().getId(),
                i.getQuarto().getId(), i.getDataEntrada(), i.getDataPrevistaAlta(), i.getDataEfetivaAlta(),
                i.getObservacoes(), i.emAndamento() ? "EM_ANDAMENTO" : "ENCERRADA");
    }
}
