package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.CoreException;

public class CustomerNotFoundException extends CoreException {
  public CustomerNotFoundException() {
    super("Customer not found");
  }
}
