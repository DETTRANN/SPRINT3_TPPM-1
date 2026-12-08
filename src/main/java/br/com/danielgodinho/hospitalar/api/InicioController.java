package br.com.danielgodinho.hospitalar.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class InicioController {
    @GetMapping("/")
    public Map<String, Object> inicio() {
        return Map.of("projeto", "Sistema Hospitalar - Sprint 3",
                "responsavel", "Daniel Heber de Souza Godinho",
                "endpoints", new String[]{"/pacientes", "/profissionais", "/consultas", "/internacoes",
                        "/quartos", "/emergencias", "/cirurgias", "/encaminhamentos", "/salas", "/atendimentos", "/indicadores", "/app/index.html"},
                "documentacao", "README.md");
    }
}
