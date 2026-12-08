package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.dominio.SalaCirurgica;
import br.com.danielgodinho.hospitalar.repositorio.SalaCirurgicaRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/salas")
public class SalaCirurgicaController {
    private final SalaCirurgicaRepository salas;
    public SalaCirurgicaController(SalaCirurgicaRepository salas) { this.salas = salas; }
    public record Entrada(@NotBlank String numero) { }

    @GetMapping
    public List<SalaCirurgica> listar() { return salas.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalaCirurgica criar(@Valid @RequestBody Entrada e) { return salas.save(new SalaCirurgica(e.numero())); }
}
