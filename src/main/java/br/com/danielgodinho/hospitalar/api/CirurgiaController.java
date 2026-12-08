package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.servico.AgendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@RestController
@RequestMapping("/cirurgias")
public class CirurgiaController {
    private final AgendaService agenda;

    public CirurgiaController(AgendaService agenda) { this.agenda = agenda; }

    @GetMapping
    public List<CirurgiaSaida> listar() { return agenda.listarCirurgias(); }

    @GetMapping("/{id}")
    public CirurgiaSaida consultar(@PathVariable UUID id) { return agenda.consultarCirurgia(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CirurgiaSaida agendar(@Valid @RequestBody CirurgiaEntrada entrada) { return agenda.agendarCirurgia(entrada); }

    @PatchMapping("/{id}/iniciar")
    public CirurgiaSaida iniciar(@PathVariable UUID id, @Valid @RequestBody IniciarCirurgiaEntrada entrada) {
        return agenda.iniciarCirurgia(id, entrada);
    }

    @PatchMapping("/{id}/concluir")
    public CirurgiaSaida concluir(@PathVariable UUID id, @RequestBody ConcluirCirurgiaEntrada entrada) {
        return agenda.concluirCirurgia(id, entrada);
    }

    @PatchMapping("/{id}/cancelar")
    public CirurgiaSaida cancelar(@PathVariable UUID id) { return agenda.cancelarCirurgia(id); }
}
