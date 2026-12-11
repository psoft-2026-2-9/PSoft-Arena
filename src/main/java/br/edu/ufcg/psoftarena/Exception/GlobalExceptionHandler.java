package br.edu.ufcg.psoftarena.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProfessorNaoResponsavelPelaTurmaException.class)
    public ResponseEntity<ProblemDetail> tratarProfessorNaoResponsavelPelaTurma(
            ProfessorNaoResponsavelPelaTurmaException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage()));
    }

    @ExceptionHandler(EstudanteNaoPertenceTurmaException.class)
    public ResponseEntity<ProblemDetail> tratarEstudanteNaoPertenceTurma(
            EstudanteNaoPertenceTurmaException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ProblemDetail> tratarRecursoNaoEncontrado(
            RecursoNaoEncontradoException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage()));
    }

    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ResponseEntity<ProblemDetail> tratarRequisicaoInvalida(RequisicaoInvalidaException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage()));
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ProblemDetail> tratarRegraNegocio(RegraNegocioException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage()));
    }
}
