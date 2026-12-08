package br.com.danielgodinho.hospitalar.servico;

import br.com.danielgodinho.hospitalar.api.ApiDtos.QuartoSaida;
import br.com.danielgodinho.hospitalar.dominio.*;
import br.com.danielgodinho.hospitalar.repositorio.AtendimentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class IndicadoresService {
    private final AtendimentoRepository atendimentos;
    private final CadastroService cadastro;

    public IndicadoresService(AtendimentoRepository atendimentos, CadastroService cadastro) {
        this.atendimentos = atendimentos;
        this.cadastro = cadastro;
    }

    public record AtendimentoSaida(UUID id, UUID pacienteId, UUID profissionalId, LocalDateTime dataHora, String modalidade, String situacao) { }
    public record Indicadores(long consultasRealizadas, Map<String,Long> porModalidade, long quartosDisponiveis,
                              long quartosOcupados, long quartosComVaga, Map<UUID,Long> porProfissional) { }

    public List<AtendimentoSaida> listar(UUID paciente, UUID profissional, String situacao) {
        return ConsultasFuncionais.filtrar(atendimentos.findAll(),
                a -> (paciente == null || paciente.equals(a.getPaciente().getId()))
                    && (profissional == null || profissional.equals(a.getProfissional().getId()))
                    && (situacao == null || situacao.equalsIgnoreCase(RegrasAgenda.situacao(a))),
                Comparator.comparing(Atendimento::getDataHora))
                .stream().map(a -> new AtendimentoSaida(a.getId(), a.getPaciente().getId(), a.getProfissional().getId(),
                    a.getDataHora(), RegrasAgenda.modalidade(a), RegrasAgenda.situacao(a))).toList();
    }

    public Indicadores consultar(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && fim.isBefore(inicio)) throw new IllegalArgumentException("Período inválido");
        List<Atendimento> dados = ConsultasFuncionais.filtrar(atendimentos.findAll(),
                a -> (inicio == null || !a.getDataHora().toLocalDate().isBefore(inicio))
                    && (fim == null || !a.getDataHora().toLocalDate().isAfter(fim)), Comparator.comparing(Atendimento::getDataHora));
        List<QuartoSaida> quartos = cadastro.listarQuartos();
        return new Indicadores(ConsultasFuncionais.contar(dados, a -> a instanceof Consulta c && c.getSituacao() == SituacaoConsulta.CONCLUIDA),
                ConsultasFuncionais.agrupar(dados, RegrasAgenda::modalidade),
                ConsultasFuncionais.contar(quartos, q -> q.ocupacaoAtual() == 0),
                ConsultasFuncionais.contar(quartos, q -> q.ocupacaoAtual() > 0),
                ConsultasFuncionais.contar(quartos, q -> q.vagasLivres() > 0),
                ConsultasFuncionais.agrupar(dados, a -> a.getProfissional().getId()));
    }
}
