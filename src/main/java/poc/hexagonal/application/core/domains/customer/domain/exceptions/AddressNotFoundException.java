package poc.hexagonal.application.core.domains.customer.domain.exceptions;

import poc.hexagonal.application.core.exceptions.BusinessRuleException;

public class AddressNotFoundException extends BusinessRuleException {
  public AddressNotFoundException() {
    super("Address not found");
  }
}
