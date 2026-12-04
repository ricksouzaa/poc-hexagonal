package poc.hexagonal.application.core.exceptions;

/** Uma dependência externa necessária ao caso de uso está indisponível no momento. */
public abstract class UnavailableException extends CoreException {
  protected UnavailableException(String message) {
    super(message);
  }
}
