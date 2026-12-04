package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.UnavailableException;

public class AddressLookupUnavailableException extends UnavailableException {
  public AddressLookupUnavailableException() {
    super("Address lookup is unavailable, try again later");
  }
}
