package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.BusinessRuleException;

public class InvalidZipCodeException extends BusinessRuleException {
  public InvalidZipCodeException() {
    super("Invalid zip code (It must have size to 8)");
  }
}
