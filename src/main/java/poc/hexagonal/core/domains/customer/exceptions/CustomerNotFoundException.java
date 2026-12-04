package poc.hexagonal.core.domains.customer.exceptions;

import poc.hexagonal.core.exceptions.NotFoundException;

public class CustomerNotFoundException extends NotFoundException {
  public CustomerNotFoundException() {
    super("Customer not found");
  }
}
