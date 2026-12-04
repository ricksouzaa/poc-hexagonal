package poc.hexagonal.core.domains.customer.domain.exceptions;

import poc.hexagonal.core.exceptions.BusinessRuleException;

public class AddressNotInformedException extends BusinessRuleException {
  public AddressNotInformedException() {
    super("Address not informed");
  }
}
