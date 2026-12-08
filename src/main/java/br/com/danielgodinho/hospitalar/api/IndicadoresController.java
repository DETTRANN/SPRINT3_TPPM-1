package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.servico.IndicadoresService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
public class IndicadoresController {
    private final IndicadoresService indicadores;
    public IndicadoresController(IndicadoresService indicadores) { this.indicadores = indicadores; }

    @GetMapping("/atendimentos")
    public List<IndicadoresService.AtendimentoSaida> listar(@RequestParam(required = false) UUID pacienteId,
            @RequestParam(required = false) UUID profissionalId, @RequestParam(required = false) String situacao) {
        return indicadores.listar(pacienteId, profissionalId, situacao);
    }

    @GetMapping("/indicadores")
    public IndicadoresService.Indicadores consultar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return indicadores.consultar(inicio, fim);
    }
}
