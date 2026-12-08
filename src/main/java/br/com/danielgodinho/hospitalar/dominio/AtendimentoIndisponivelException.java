package br.com.danielgodinho.hospitalar.dominio;

public class AtendimentoIndisponivelException extends RegraNegocioException {
    public AtendimentoIndisponivelException(String mensagem) { super(mensagem); }
}
