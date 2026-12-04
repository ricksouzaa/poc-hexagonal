package poc.hexagonal.application.core.domains.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.BusinessRuleException;

public class InvalidZipCodeException extends BusinessRuleException {
  public InvalidZipCodeException() {
    super("Invalid zip code (It must have 8 digits)");
  }
}
