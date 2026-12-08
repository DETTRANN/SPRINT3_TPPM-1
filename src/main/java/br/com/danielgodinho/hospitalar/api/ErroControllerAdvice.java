package br.com.danielgodinho.hospitalar.api;

import br.com.danielgodinho.hospitalar.dominio.RegraNegocioException;
import br.com.danielgodinho.hospitalar.servico.RecursoNaoEncontradoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ErroControllerAdvice {
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ProblemDetail> naoEncontrado(RecursoNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({RegraNegocioException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ProblemDetail> conflito(Exception ex) {
        String mensagem = ex instanceof DataIntegrityViolationException
                ? "Conflito de integridade dos dados" : ex.getMessage();
        ResponseEntity<ProblemDetail> resposta = resposta(HttpStatus.CONFLICT, mensagem);
        resposta.getBody().setProperty("codigo", ex.getClass().getSimpleName());
        return resposta;
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ProblemDetail> requisicaoInvalida(Exception ex) {
        return resposta(HttpStatus.BAD_REQUEST, ex instanceof HttpMessageNotReadableException
                ? "JSON inválido ou valor fora das categorias permitidas" : ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> validacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return resposta(HttpStatus.BAD_REQUEST, mensagem);
    }

    private ResponseEntity<ProblemDetail> resposta(HttpStatus status, String mensagem) {
        ProblemDetail detalhe = ProblemDetail.forStatusAndDetail(status, mensagem);
        detalhe.setTitle(status.getReasonPhrase());
        return ResponseEntity.status(status).body(detalhe);
    }
}
