package poc.hexagonal.application.core.domains.customer.domain;

import poc.hexagonal.application.core.domains.customer.domain.exceptions.InvalidTaxIdNumberException;
import poc.hexagonal.application.core.domains.customer.domain.exceptions.InvalidZipCodeException;

/**
 * Regras de formato dos dados do cliente. Chamada pelo build() do Customer e pelo Address,
 * então nenhum dos dois existe com CPF ou CEP inválido.
 */
public final class CustomerValidator {

  private CustomerValidator() {
  }

  /** CPF: 11 dígitos e dígitos verificadores válidos. Devolve só os dígitos. */
  public static String taxIdNumber(String value) {
    var digits = onlyDigits(value);
    if (!digits.matches("\\d{11}") || digits.chars().distinct().count() == 1
        || checkDigit(digits, 9) != digits.charAt(9) - '0'
        || checkDigit(digits, 10) != digits.charAt(10) - '0') {
      throw new InvalidTaxIdNumberException();
    }
    return digits;
  }

  /** CEP: 8 dígitos. Devolve só os dígitos. */
  public static String zipCode(String value) {
    var digits = onlyDigits(value);
    if (!digits.matches("\\d{8}")) {
      throw new InvalidZipCodeException();
    }
    return digits;
  }

  private static String onlyDigits(String value) {
    return value == null ? "" : value.replaceAll("\\D", "");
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
