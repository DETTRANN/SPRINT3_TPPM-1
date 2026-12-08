package br.com.danielgodinho.hospitalar.servico;

import br.com.danielgodinho.hospitalar.dominio.*;
import java.time.LocalDateTime;

public final class RegrasAgenda {
    private RegrasAgenda() { }

    public static boolean sobrepoe(LocalDateTime inicio, LocalDateTime fim, LocalDateTime outroInicio, LocalDateTime outroFim) {
        return inicio.isBefore(outroFim) && outroInicio.isBefore(fim);
    }

    public static LocalDateTime fim(Atendimento a) {
        return a instanceof ProcedimentoCirurgico c ? c.getDataHoraFim() : a.getDataHora().plusMinutes(30);
    }

    public static boolean ocupa(Atendimento a) {
        if (a instanceof Consulta c) return c.ocupaAgenda();
        if (a instanceof ProcedimentoCirurgico c) return c.ocupaAgenda();
        if (a instanceof AtendimentoEmergencia e) return e.getSituacao() != SituacaoEmergencia.CONCLUIDO;
        return false;
    }

    public static String situacao(Atendimento a) {
        if (a instanceof Consulta c) return c.getSituacao().name();
        if (a instanceof ProcedimentoCirurgico c) return c.getSituacao().name();
        if (a instanceof AtendimentoEmergencia e) return e.getSituacao().name();
        throw new IllegalArgumentException("Modalidade desconhecida");
    }

    public static String modalidade(Atendimento a) {
        if (a instanceof Consulta c) return c.getTipo().name();
        return a instanceof ProcedimentoCirurgico ? "CIRURGIA" : "EMERGENCIA";
    }
}
