package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.NotFoundException;

public class CustomerNotFoundException extends NotFoundException {
  public CustomerNotFoundException() {
    super("Customer not found");
  }
}
