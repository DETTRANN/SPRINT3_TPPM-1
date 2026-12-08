package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.servico.AgendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@RestController
@RequestMapping("/emergencias")
public class EmergenciaController {
    private final AgendaService agenda;

    public EmergenciaController(AgendaService agenda) { this.agenda = agenda; }

    @GetMapping
    public List<EmergenciaSaida> listar() { return agenda.listarEmergencias(); }

    @GetMapping("/{id}")
    public EmergenciaSaida consultar(@PathVariable UUID id) { return agenda.consultarEmergencia(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmergenciaSaida registrar(@Valid @RequestBody EmergenciaEntrada entrada) {
        return agenda.registrarEmergencia(entrada);
    }

    @PatchMapping("/{id}/situacao")
    public EmergenciaSaida situacao(@PathVariable UUID id, @Valid @RequestBody SituacaoEmergenciaEntrada entrada) {
        return agenda.mudarSituacaoEmergencia(id, entrada);
    }
}
