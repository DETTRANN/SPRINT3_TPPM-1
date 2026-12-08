package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
public class SalaCirurgica {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, unique = true)
    private String numero;

    protected SalaCirurgica() { }

    public SalaCirurgica(String numero) {
        if (numero == null || numero.isBlank()) throw new IllegalArgumentException("Número da sala obrigatório");
        this.numero = numero.trim();
    }

    public UUID getId() { return id; }
    public String getNumero() { return numero; }
}
