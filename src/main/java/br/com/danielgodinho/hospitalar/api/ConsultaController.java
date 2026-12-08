package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.servico.AgendaService;
import br.com.danielgodinho.hospitalar.servico.ConsultasFuncionais;
import br.com.danielgodinho.hospitalar.dominio.SituacaoConsulta;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@RestController
@RequestMapping("/consultas")
public class ConsultaController {
    private final AgendaService agenda;

    public ConsultaController(AgendaService agenda) { this.agenda = agenda; }

    @GetMapping
    public List<ConsultaSaida> listar(@RequestParam(required = false) UUID pacienteId,
                                     @RequestParam(required = false) UUID profissionalId,
                                     @RequestParam(required = false) SituacaoConsulta situacao) {
        return ConsultasFuncionais.filtrar(agenda.listarConsultas(),
                c -> (pacienteId == null || pacienteId.equals(c.pacienteId()))
                    && (profissionalId == null || profissionalId.equals(c.profissionalId()))
                    && (situacao == null || situacao == c.situacao()),
                java.util.Comparator.comparing(ConsultaSaida::dataHora));
    }

    @GetMapping("/{id}")
    public ConsultaSaida consultar(@PathVariable UUID id) { return agenda.consultar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConsultaSaida agendar(@Valid @RequestBody ConsultaEntrada entrada) {
        return agenda.agendarConsulta(entrada);
    }

    @PatchMapping("/{id}/situacao")
    public ConsultaSaida mudarSituacao(@PathVariable UUID id, @Valid @RequestBody SituacaoConsultaEntrada entrada) {
        return agenda.mudarSituacaoConsulta(id, entrada);
    }

    @PatchMapping("/{id}/observacoes")
    public ConsultaSaida registrarObservacoes(@PathVariable UUID id, @Valid @RequestBody ObservacoesEntrada entrada) {
        return agenda.atualizarObservacoesConsulta(id, entrada);
    }
}
