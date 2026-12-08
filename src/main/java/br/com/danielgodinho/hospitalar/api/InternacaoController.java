package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.servico.InternacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@RestController
@RequestMapping("/internacoes")
public class InternacaoController {
    private final InternacaoService internacoes;

    public InternacaoController(InternacaoService internacoes) { this.internacoes = internacoes; }

    @GetMapping
    public List<InternacaoSaida> listar() { return internacoes.listar(); }

    @GetMapping("/{id}")
    public InternacaoSaida consultar(@PathVariable UUID id) { return internacoes.consultar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InternacaoSaida admitir(@Valid @RequestBody InternacaoEntrada entrada) {
        return internacoes.admitir(entrada);
    }

    @PatchMapping("/{id}/alta")
    public InternacaoSaida alta(@PathVariable UUID id, @Valid @RequestBody AltaEntrada entrada) {
        return internacoes.darAlta(id, entrada);
    }

    @PatchMapping("/{id}/observacoes")
    public InternacaoSaida observacoes(@PathVariable UUID id, @Valid @RequestBody ObservacoesEntrada entrada) {
        return internacoes.atualizarObservacoes(id, entrada);
    }
}
