package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.servico.CadastroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@RestController
@RequestMapping("/profissionais")
public class ProfissionalController {
    private final CadastroService cadastro;

    public ProfissionalController(CadastroService cadastro) { this.cadastro = cadastro; }

    @GetMapping
    public List<ProfissionalSaida> listar(@RequestParam(required = false) String especialidade) {
        return cadastro.listarProfissionais(especialidade);
    }

    @GetMapping("/{id}")
    public ProfissionalSaida consultar(@PathVariable UUID id) {
        return ApiMapper.profissional(cadastro.buscarProfissional(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfissionalSaida criar(@Valid @RequestBody ProfissionalEntrada entrada) {
        return cadastro.criarProfissional(entrada);
    }

    @PutMapping("/{id}")
    public ProfissionalSaida atualizar(@PathVariable UUID id, @Valid @RequestBody ProfissionalEntrada entrada) {
        return cadastro.atualizarProfissional(id, entrada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) { cadastro.excluirProfissional(id); }
}
