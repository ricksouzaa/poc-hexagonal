package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.UnavailableException;

public class AddressLocatorUnavailableException extends UnavailableException {
  public AddressLocatorUnavailableException() {
    super("Address lookup is unavailable, try again later");
  }
}
