package poc.hexagonal.core.domains.customer.domain;

import poc.hexagonal.core.domains.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.core.domains.customer.domain.exceptions.InvalidCustomerNameException;
import poc.hexagonal.core.domains.customer.domain.exceptions.InvalidTaxIdNumberException;
import poc.hexagonal.core.domains.customer.domain.exceptions.InvalidZipCodeException;

/**
 * Todas as regras dos dados do cliente num lugar só. O Customer e o Address chamam estes
 * métodos ao serem construídos, e qualquer outro ponto do núcleo pode reutilizá-los sem
 * precisar instanciar um Customer. Cada método devolve o valor normalizado ou lança a
 * exceção de negócio correspondente.
 */
public final class CustomerValidator {

  private CustomerValidator() {
  }

  /** Nome: obrigatório. Devolve sem espaços nas pontas. */
  public static String name(String value) {
    if (value == null || value.isBlank()) {
      throw new InvalidCustomerNameException();
    }
    return value.strip();
  }

  /** Endereço: obrigatório (o CEP dele já é validado pelo próprio Address). */
  public static Address address(Address value) {
    if (value == null) {
      throw new AddressNotInformedException();
    }
    return value;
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
