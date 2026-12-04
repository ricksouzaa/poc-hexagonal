package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.CoreException;

public class AddressNotFoundException extends CoreException {
  public AddressNotFoundException() {
    super("Address not found");
  }
}
