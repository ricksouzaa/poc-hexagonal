package poc.hexagonal.application.core.customer.domain;

import poc.hexagonal.application.core.customer.domain.exceptions.InvalidTaxIdNumberException;

/**
 * CPF. Normaliza para só dígitos e valida tamanho e dígitos verificadores ao nascer:
 * se um {@code TaxIdNumber} existe, ele é válido.
 */
public record TaxIdNumber(String value) {

  public TaxIdNumber {
    value = value == null ? "" : value.replaceAll("\\D", "");
    if (!isValid(value)) {
      throw new InvalidTaxIdNumberException();
    }
  }

  private static boolean isValid(String digits) {
    if (!digits.matches("\\d{11}") || digits.chars().distinct().count() == 1) {
      return false;
    }
    return checkDigit(digits, 9) == digits.charAt(9) - '0'
        && checkDigit(digits, 10) == digits.charAt(10) - '0';
  }

  private static int checkDigit(String digits, int length) {
    int sum = 0;
    for (int i = 0; i < length; i++) {
      sum += (digits.charAt(i) - '0') * (length + 1 - i);
    }
    int rest = (sum * 10) % 11;
    return rest == 10 ? 0 : rest;
  }
}
