package poc.hexagonal.core.domains.customer.domain.exceptions;

import poc.hexagonal.core.exceptions.BusinessRuleException;

public class InvalidCustomerNameException extends BusinessRuleException {
  public InvalidCustomerNameException() {
    super("Customer name is required");
  }
}
