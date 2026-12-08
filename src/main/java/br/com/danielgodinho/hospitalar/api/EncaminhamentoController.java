package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.servico.EncaminhamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@RestController
@RequestMapping("/encaminhamentos")
public class EncaminhamentoController {
    private final EncaminhamentoService encaminhamentos;

    public EncaminhamentoController(EncaminhamentoService encaminhamentos) {
        this.encaminhamentos = encaminhamentos;
    }

    @GetMapping
    public List<EncaminhamentoSaida> listar() { return encaminhamentos.listar(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EncaminhamentoSaida criar(@Valid @RequestBody EncaminhamentoEntrada entrada) {
        return encaminhamentos.criar(entrada);
    }
}
