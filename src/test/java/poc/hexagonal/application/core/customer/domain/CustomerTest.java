package poc.hexagonal.application.core.customer.domain;

import org.junit.jupiter.api.Test;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidCustomerNameException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidTaxIdNumberException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidZipCodeException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Regras do domínio testadas sem mock nenhum: só objetos. */
class CustomerTest {

  private static final TaxIdNumber CPF     = new TaxIdNumber("529.982.247-25");
  private static final Address     ADDRESS = new Address(new ZipCode("01310-100"), "Av. Paulista", "", "Bela Vista", "São Paulo", "SP");

  @Test
  void taxIdNumberIsNormalizedAndChecksTheVerificationDigits() {
    assertEquals("52998224725", CPF.value());
    assertThrows(InvalidTaxIdNumberException.class, () -> new TaxIdNumber("12345678901"));
    assertThrows(InvalidTaxIdNumberException.class, () -> new TaxIdNumber("11111111111"));
  }

  @Test
  void zipCodeIsNormalizedAndMustHaveEightDigits() {
    assertEquals("01310100", new ZipCode("01310-100").value());
    assertThrows(InvalidZipCodeException.class, () -> new ZipCode("0131010"));
  }

  @Test
  void addressIsAValueObject() {
    var same = new Address(new ZipCode("01310100"), "Av. Paulista", "", "Bela Vista", "São Paulo", "SP");
    assertEquals(ADDRESS, same);
  }

  @Test
  void buildGeneratesTheIdentityInTheDomain() {
    var first = valid().build();
    var second = valid().build();
    assertNotEquals(first.getId(), second.getId());
  }

  @Test
  void buildValidatesEverythingAtOnce() {
    assertThrows(InvalidCustomerNameException.class, () -> valid().name(" ").build());
    assertThrows(InvalidTaxIdNumberException.class, () -> valid().taxIdNumber(null).build());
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

  private static Customer.Builder valid() {
    return Customer.builder().name("Maria").taxIdNumber(CPF).address(ADDRESS);
  }
}
