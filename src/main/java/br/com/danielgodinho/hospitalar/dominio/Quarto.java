package br.com.danielgodinho.hospitalar.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.util.UUID;

@Entity
public class Quarto {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, unique = true)
    private String numero;
    private int andar;
    private int capacidadeMaxima;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoQuarto tipo;

    protected Quarto() { }

    public Quarto(String numero, int andar, int capacidadeMaxima, TipoQuarto tipo) {
        atualizar(numero, andar, capacidadeMaxima, tipo);
    }

    public void atualizar(String numero, int andar, int capacidadeMaxima, TipoQuarto tipo) {
        if (numero == null || numero.isBlank()) throw new IllegalArgumentException("Número do quarto obrigatório");
        if (andar < 0) throw new IllegalArgumentException("Andar não pode ser negativo");
        if (tipo == null || capacidadeMaxima < 1) throw new IllegalArgumentException("Tipo e capacidade positiva são obrigatórios");
        if (tipo != TipoQuarto.COLETIVO && capacidadeMaxima != 1)
            throw new IllegalArgumentException("Quartos individuais e UTI comportam exatamente um paciente");
        if (tipo == TipoQuarto.COLETIVO && capacidadeMaxima < 2)
            throw new IllegalArgumentException("Quarto coletivo precisa de pelo menos duas vagas");
        this.numero = numero.trim();
        this.andar = andar;
        this.capacidadeMaxima = capacidadeMaxima;
        this.tipo = tipo;
    }

    public boolean temVaga(long ocupacaoAtual) { return ocupacaoAtual < capacidadeMaxima; }
    public long vagasLivres(long ocupacaoAtual) { return capacidadeMaxima - ocupacaoAtual; }
    public String situacao(long ocupacaoAtual) { return ocupacaoAtual == 0 ? "DISPONIVEL" : "OCUPADO"; }
    public UUID getId() { return id; }
    public String getNumero() { return numero; }
    public int getAndar() { return andar; }
    public int getCapacidadeMaxima() { return capacidadeMaxima; }
    public TipoQuarto getTipo() { return tipo; }
}
