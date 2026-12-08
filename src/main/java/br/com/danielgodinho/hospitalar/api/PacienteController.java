package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.servico.CadastroService;
import br.com.danielgodinho.hospitalar.servico.HistoricoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@RestController
@RequestMapping("/pacientes")
public class PacienteController {
    private final CadastroService cadastro;
    private final HistoricoService historico;

    public PacienteController(CadastroService cadastro, HistoricoService historico) {
        this.cadastro = cadastro;
        this.historico = historico;
    }

    @GetMapping
    public List<PacienteSaida> listar() { return cadastro.listarPacientes(); }

    @GetMapping("/{id}")
    public PacienteSaida consultar(@PathVariable UUID id) { return ApiMapper.paciente(cadastro.buscarPaciente(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PacienteSaida criar(@Valid @RequestBody PacienteEntrada entrada) { return cadastro.criarPaciente(entrada); }

    @PutMapping("/{id}")
    public PacienteSaida atualizar(@PathVariable UUID id, @Valid @RequestBody PacienteEntrada entrada) {
        return cadastro.atualizarPaciente(id, entrada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) { cadastro.excluirPaciente(id); }

    @GetMapping("/{id}/historico")
    public HistoricoSaida historico(@PathVariable UUID id) { return historico.consultar(id); }
}
