package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.BusinessRuleException;

public class InvalidTaxIdNumberException extends BusinessRuleException {
  public InvalidTaxIdNumberException() {
    super("Invalid tax id number (It must have size to 11)");
  }
}
