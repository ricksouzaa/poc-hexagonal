package poc.hexagonal.core.domains.customer.domain.exceptions;

import poc.hexagonal.core.exceptions.BusinessRuleException;

public class InvalidTaxIdNumberException extends BusinessRuleException {
  public InvalidTaxIdNumberException() {
    super("Invalid tax id number (CPF with 11 digits and valid check digits)");
  }
}
