package br.com.danielgodinho.hospitalar.dominio;

public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) { super(mensagem); }
}
