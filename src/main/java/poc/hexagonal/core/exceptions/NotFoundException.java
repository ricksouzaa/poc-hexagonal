package poc.hexagonal.core.exceptions;

/** O recurso pedido não existe. */
public abstract class NotFoundException extends CoreException {
  protected NotFoundException(String message) {
    super(message);
  }
}
