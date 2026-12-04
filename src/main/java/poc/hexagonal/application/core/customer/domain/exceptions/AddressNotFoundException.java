package poc.hexagonal.application.core.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.BusinessRuleException;

public class AddressNotFoundException extends BusinessRuleException {
  public AddressNotFoundException() {
    super("Address not found");
  }
}
