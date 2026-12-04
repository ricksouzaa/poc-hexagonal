package poc.hexagonal.core.domains.customer.domain;

import org.junit.jupiter.api.Test;
import poc.hexagonal.core.domains.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.core.domains.customer.domain.exceptions.InvalidCustomerNameException;
import poc.hexagonal.core.domains.customer.domain.exceptions.InvalidTaxIdNumberException;
import poc.hexagonal.core.domains.customer.domain.exceptions.InvalidZipCodeException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Regras do domínio testadas sem mock nenhum: só objetos. */
class CustomerTest {

  private static final Address ADDRESS = new Address("01310-100", "Av. Paulista", "", "Bela Vista", "São Paulo", "SP");

  @Test
  void buildNormalizesAndValidatesTheTaxIdNumber() {
    assertEquals("52998224725", valid().taxIdNumber("529.982.247-25").build().getTaxIdNumber());
    assertThrows(InvalidTaxIdNumberException.class, () -> valid().taxIdNumber("12345678901").build());
    assertThrows(InvalidTaxIdNumberException.class, () -> valid().taxIdNumber("11111111111").build());
    assertThrows(InvalidTaxIdNumberException.class, () -> valid().taxIdNumber(null).build());
  }

  @Test
  void addressNormalizesAndValidatesTheZipCode() {
    assertEquals("01310100", ADDRESS.zipCode());
    assertThrows(InvalidZipCodeException.class, () -> new Address("0131010", null, null, null, null, null));
    assertThrows(InvalidZipCodeException.class, () -> new Address(null, null, null, null, null, null));
  }

  @Test
  void buildGeneratesTheIdentityInTheDomain() {
    assertNotEquals(valid().build().getId(), valid().build().getId());
  }

  @Test
  void buildValidatesEverythingAtOnce() {
    assertThrows(InvalidCustomerNameException.class, () -> valid().name(" ").build());
    assertThrows(AddressNotInformedException.class, () -> valid().address(null).build());
  }

  @Test
  void toBuilderKeepsTheIdAndTheOriginalIsUntouched() {
    var original = valid().build();
    var renamed = original.toBuilder().name("Maria Silva").build();

    assertEquals(original.getId(), renamed.getId());
    assertEquals("Maria Silva", renamed.getName());
    assertEquals("Maria", original.getName());
  }

  @Test
  void anUpdateCannotBreakTheInvariants() {
    var customer = valid().build();
    assertThrows(InvalidCustomerNameException.class, () -> customer.toBuilder().name(null).build());
  }

  @Test
  void validatorCanBeUsedWithoutACustomer() {
    assertEquals("52998224725", CustomerValidator.taxIdNumber("529.982.247-25"));
    assertEquals("01310100", CustomerValidator.zipCode("01310-100"));
    assertEquals("Maria", CustomerValidator.name("  Maria "));
    assertThrows(InvalidCustomerNameException.class, () -> CustomerValidator.name(""));
    assertThrows(AddressNotInformedException.class, () -> CustomerValidator.address(null));
  }

  private static Customer.CustomerBuilder valid() {
    return Customer.builder().name("Maria").taxIdNumber("52998224725").address(ADDRESS);
  }
}
