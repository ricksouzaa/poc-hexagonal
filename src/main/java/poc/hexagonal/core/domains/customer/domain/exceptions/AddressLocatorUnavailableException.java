package poc.hexagonal.core.domains.customer.domain.exceptions;

import poc.hexagonal.core.exceptions.UnavailableException;

public class AddressLocatorUnavailableException extends UnavailableException {
  public AddressLocatorUnavailableException() {
    super("Address lookup is unavailable, try again later");
  }
}
