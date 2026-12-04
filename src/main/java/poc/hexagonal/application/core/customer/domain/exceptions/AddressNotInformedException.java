package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.CoreException;

public class AddressNotInformedException extends CoreException {
  public AddressNotInformedException() {
    super("Address not informed");
  }
}
