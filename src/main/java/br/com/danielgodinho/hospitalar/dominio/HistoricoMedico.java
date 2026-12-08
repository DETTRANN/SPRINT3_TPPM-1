package br.com.danielgodinho.hospitalar.dominio;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public final class HistoricoMedico {
    private final UUID pacienteId;
    private final List<Consulta> consultasConcluidas;
    private final List<Internacao> internacoes;

    public HistoricoMedico(Paciente paciente, List<Consulta> consultas, List<Internacao> internacoes) {
        this.pacienteId = paciente.getId();
        if (Stream.concat(consultas.stream().map(Consulta::getPaciente),
                internacoes.stream().map(Internacao::getPaciente))
                .anyMatch(p -> !p.getId().equals(pacienteId))) {
            throw new RegraNegocioException("Histórico não pode reunir registros de pacientes diferentes");
        }
        this.consultasConcluidas = consultas.stream()
                .filter(c -> c.getSituacao() == SituacaoConsulta.CONCLUIDA).toList();
        this.internacoes = List.copyOf(internacoes);
    }

    public UUID getPacienteId() { return pacienteId; }
    public List<Consulta> listarConsultas() { return consultasConcluidas; }
    public List<Internacao> listarInternacoes() { return internacoes; }
    public List<String> consultarObservacoes() {
        return Stream.concat(consultasConcluidas.stream().map(Consulta::getObservacoes),
                internacoes.stream().map(Internacao::getObservacoes))
                .filter(s -> s != null && !s.isBlank()).toList();
    }
}
