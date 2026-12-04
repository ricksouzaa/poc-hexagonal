package poc.hexagonal.adapters.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import poc.hexagonal.core.exceptions.BusinessRuleException;
import poc.hexagonal.core.exceptions.CoreException;
import poc.hexagonal.core.exceptions.NotFoundException;
import poc.hexagonal.core.exceptions.UnavailableException;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

/**
 * Único ponto onde exceções do núcleo viram status HTTP. Mora no adapter REST porque
 * conhece HTTP; o núcleo só diz o que aconteceu (não encontrado, regra violada...).
 */
@RestControllerAdvice
@RequiredArgsConstructor
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

  private final MessageSource messageSource;

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<Object> handleNotFound(NotFoundException ex, WebRequest request) {
    return problem(ex, NOT_FOUND, request);
  }

  @ExceptionHandler(BusinessRuleException.class)
  public ResponseEntity<Object> handleBusinessRule(BusinessRuleException ex, WebRequest request) {
    return problem(ex, BAD_REQUEST, request);
  }

  @ExceptionHandler(UnavailableException.class)
  public ResponseEntity<Object> handleUnavailable(UnavailableException ex, WebRequest request) {
    return problem(ex, SERVICE_UNAVAILABLE, request);
  }

  /** Rede de segurança: qualquer outra exceção do núcleo que não caiu num tratamento específico acima. */
  @ExceptionHandler(CoreException.class)
  public ResponseEntity<Object> handleCoreException(CoreException ex, WebRequest request) {
    return problem(ex, BAD_REQUEST, request);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> handleAllException(Exception ex, WebRequest request) {
    return handleExceptionInternal(ex, null, new HttpHeaders(), INTERNAL_SERVER_ERROR, request);
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    var body = ProblemDetail.forStatusAndDetail(status, createErrorDetails(ex.getBindingResult()).toString());
    return handleExceptionInternal(ex, body, new HttpHeaders(), status, request);
  }

  /** Método auxiliar (não é override): monta o ProblemDetail que os handlers acima repetiriam. */
  private ResponseEntity<Object> problem(CoreException ex, HttpStatus status, WebRequest request) {
    var body = createProblemDetail(ex, status, ex.getMessage(), ex.getClass().getName(), null, request);
    return handleExceptionInternal(ex, body, new HttpHeaders(), status, request);
  }

  private List<String> createErrorDetails(BindingResult bindingResult) {
    return bindingResult
        .getAllErrors()
        .stream()
        .map(this::getMessage)
        .toList();
  }

  private String getMessage(ObjectError field) {
    return messageSource.getMessage(field, LocaleContextHolder.getLocale());
  }
}
