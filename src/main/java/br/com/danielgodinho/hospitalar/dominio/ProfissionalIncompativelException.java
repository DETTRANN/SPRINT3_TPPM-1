package br.com.danielgodinho.hospitalar.dominio;

public class ProfissionalIncompativelException extends RegraNegocioException {
    public ProfissionalIncompativelException(String mensagem) { super(mensagem); }
}
