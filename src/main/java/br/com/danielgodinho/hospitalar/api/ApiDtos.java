package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.dominio.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class ApiDtos {
    private ApiDtos() { }

    public record PacienteEntrada(@NotBlank String nome, @NotBlank String cpf,
                                  @NotNull LocalDate dataNascimento, @NotBlank String telefone,
                                  @NotBlank String endereco, @Email @NotBlank String email) { }

    public record PacienteSaida(UUID id, String nome, String cpf, LocalDate dataNascimento,
                                String telefone, String endereco, String email) { }

    public record ProfissionalEntrada(@NotBlank String nome, @NotBlank String registroProfissional,
                                      @NotBlank String telefone, @Email @NotBlank String email,
                                      @NotNull CategoriaProfissional categoria,
                                      String especialidade, String areaCirurgica) { }

    public record ProfissionalSaida(UUID id, String nome, String registroProfissional, String telefone,
                                    String email, CategoriaProfissional categoria, String especialidade,
                                    String areaCirurgica) { }

    public record EncaminhamentoEntrada(@NotNull UUID pacienteId, @NotNull UUID clinicoId,
                                        @NotBlank String especialidadeDestino, @NotBlank String justificativa,
                                        @NotNull LocalDateTime dataHora) { }

    public record EncaminhamentoSaida(UUID id, UUID pacienteId, UUID clinicoId, String especialidadeDestino,
                                      String justificativa, LocalDateTime dataHora) { }

    public record QuartoEntrada(@NotBlank String numero, @Min(0) int andar,
                                @Positive int capacidadeMaxima, @NotNull TipoQuarto tipo) { }

    public record QuartoSaida(UUID id, String numero, int andar, int capacidadeMaxima,
                              TipoQuarto tipo, long ocupacaoAtual, long vagasLivres, String situacao) { }

    public record ConsultaEntrada(@NotNull UUID pacienteId, @NotNull UUID profissionalId,
                                  @NotNull LocalDateTime dataHora, @NotNull TipoConsulta tipo,
                                  @NotBlank String motivo, String especialidadeSolicitada) { }

    public record ConsultaSaida(UUID id, UUID pacienteId, UUID profissionalId, LocalDateTime dataHora,
                                TipoConsulta tipo, String motivo, String especialidadeSolicitada,
                                SituacaoConsulta situacao, String observacoes) { }

    public record SituacaoConsultaEntrada(@NotNull SituacaoConsulta situacao, String observacoes) { }

    public record ObservacoesEntrada(@NotBlank String observacoes) { }

    public record EmergenciaEntrada(@NotNull UUID pacienteId, @NotNull UUID profissionalId,
                                    @NotNull LocalDateTime dataHora, @NotNull PrioridadeEmergencia prioridade) { }

    public record EmergenciaSaida(UUID id, UUID pacienteId, UUID profissionalId, LocalDateTime dataHora,
                                  PrioridadeEmergencia prioridade, SituacaoEmergencia situacao, String observacoes) { }

    public record SituacaoEmergenciaEntrada(@NotNull SituacaoEmergencia situacao, String observacoes) { }

    public record CirurgiaEntrada(@NotNull UUID pacienteId, @NotNull UUID cirurgiaoId,
                                  @NotNull LocalDateTime dataHoraPrevista, @NotBlank String descricao,
                                  @NotBlank String tipoCirurgia, String observacoesPreOperatorias,
                                  @NotNull UUID salaId, @NotNull LocalDateTime dataHoraFim) { }

    public record CirurgiaSaida(UUID id, UUID pacienteId, UUID cirurgiaoId, LocalDateTime dataHoraPrevista,
                                LocalDateTime dataHoraEfetiva, String descricao, String tipoCirurgia,
                                String observacoesPreOperatorias, String observacoesPosOperatorias,
                                SituacaoCirurgia situacao, UUID salaId, LocalDateTime dataHoraFim) { }

    public record IniciarCirurgiaEntrada(@NotNull LocalDateTime dataHoraEfetiva) { }

    public record ConcluirCirurgiaEntrada(String observacoesPosOperatorias) { }

    public record InternacaoEntrada(@NotNull UUID pacienteId, @NotNull UUID profissionalId,
                                    @NotNull UUID quartoId, @NotNull LocalDate dataEntrada,
                                    @NotNull LocalDate dataPrevistaAlta, String observacoes) { }

    public record InternacaoSaida(UUID id, UUID pacienteId, UUID profissionalId, UUID quartoId,
                                  LocalDate dataEntrada, LocalDate dataPrevistaAlta,
                                  LocalDate dataEfetivaAlta, String observacoes, String situacao) { }

    public record AltaEntrada(@NotNull LocalDate dataEfetivaAlta) { }

    public record HistoricoSaida(UUID pacienteId, List<ConsultaSaida> consultasConcluidas,
                                 List<InternacaoSaida> internacoes) { }
}
