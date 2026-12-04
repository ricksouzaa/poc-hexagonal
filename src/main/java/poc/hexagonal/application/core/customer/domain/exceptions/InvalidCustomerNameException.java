package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.BusinessRuleException;

public class InvalidCustomerNameException extends BusinessRuleException {
  public InvalidCustomerNameException() {
    super("Customer name is required");
  }
}
