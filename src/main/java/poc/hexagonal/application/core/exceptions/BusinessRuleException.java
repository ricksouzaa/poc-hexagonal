package poc.hexagonal.application.core.exceptions;

/** Os dados recebidos violam uma regra de negócio. */
public abstract class BusinessRuleException extends CoreException {
  protected BusinessRuleException(String message) {
    super(message);
  }
}
