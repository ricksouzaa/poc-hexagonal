package poc.hexagonal.core.domains.customer.domain.exceptions;

import poc.hexagonal.core.exceptions.BusinessRuleException;

public class AddressNotFoundException extends BusinessRuleException {
  public AddressNotFoundException() {
    super("Address not found");
  }
}
