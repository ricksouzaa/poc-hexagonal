package poc.hexagonal.application.core.customer.domain;

import poc.hexagonal.application.core.customer.domain.exceptions.InvalidZipCodeException;

/** CEP. Normaliza para só dígitos (a normalização saiu do adapter) e exige 8 dígitos. */
public record ZipCode(String value) {

  public ZipCode {
    value = value == null ? "" : value.replaceAll("\\D", "");
    if (!value.matches("\\d{8}")) {
      throw new InvalidZipCodeException();
    }
  }
}
