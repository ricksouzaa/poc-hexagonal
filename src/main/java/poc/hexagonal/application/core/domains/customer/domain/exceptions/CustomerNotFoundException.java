package poc.hexagonal.application.core.domains.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.NotFoundException;

public class CustomerNotFoundException extends NotFoundException {
  public CustomerNotFoundException() {
    super("Customer not found");
  }
}
