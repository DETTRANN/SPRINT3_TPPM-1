package br.com.danielgodinho.hospitalar.servico;

public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String recurso) { super(recurso + " não encontrado(a)"); }
}
