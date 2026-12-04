package poc.hexagonal.application.core.domains.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.BusinessRuleException;

public class AddressNotInformedException extends BusinessRuleException {
  public AddressNotInformedException() {
    super("Address not informed");
  }
}
