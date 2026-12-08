package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.servico.CadastroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@RestController
@RequestMapping("/quartos")
public class QuartoController {
    private final CadastroService cadastro;

    public QuartoController(CadastroService cadastro) { this.cadastro = cadastro; }

    @GetMapping
    public List<QuartoSaida> listar(@RequestParam(defaultValue = "false") boolean disponiveis) {
        return br.com.danielgodinho.hospitalar.servico.ConsultasFuncionais.filtrar(cadastro.listarQuartos(),
                q -> !disponiveis || q.vagasLivres() > 0, java.util.Comparator.comparing(QuartoSaida::numero));
    }

    @GetMapping("/{id}")
    public QuartoSaida consultar(@PathVariable UUID id) { return cadastro.consultarQuarto(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuartoSaida criar(@Valid @RequestBody QuartoEntrada entrada) { return cadastro.criarQuarto(entrada); }

    @PutMapping("/{id}")
    public QuartoSaida atualizar(@PathVariable UUID id, @Valid @RequestBody QuartoEntrada entrada) {
        return cadastro.atualizarQuarto(id, entrada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) { cadastro.excluirQuarto(id); }
}
