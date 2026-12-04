package poc.hexagonal.application.core.customer.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import poc.hexagonal.application.core.customer.application.ports.in.CustomerCommand;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorPort;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorResult.Found;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorResult.NotFound;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorResult.Unavailable;
import poc.hexagonal.application.core.customer.application.ports.out.CustomerPersistencePort;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.Customer;
import poc.hexagonal.application.core.customer.domain.CustomerId;
import poc.hexagonal.application.core.customer.domain.TaxIdNumber;
import poc.hexagonal.application.core.customer.domain.ZipCode;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressLookupUnavailableException;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotFoundException;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.application.core.customer.domain.exceptions.CustomerNotFoundException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidTaxIdNumberException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidZipCodeException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

  private static final String VALID_CPF = "52998224725";
  private static final String VALID_CEP = "01310100";

  @Mock
  private CustomerPersistencePort customerPersistencePort;

  @Mock
  private AddressLocatorPort addressLocatorPort;

  @InjectMocks
  private CustomerService customerService;

  @Test
  void itShouldThrowsInvalidTaxIdNumberExceptionWhenItIsInvalid() {
    assertThrows(InvalidTaxIdNumberException.class, () -> customerService.register(command(null, VALID_CEP)));
    assertThrows(InvalidTaxIdNumberException.class, () -> customerService.register(command("1234", VALID_CEP)));
    assertThrows(InvalidTaxIdNumberException.class, () -> customerService.register(command("12345678901", VALID_CEP)));
    verifyNoInteractions(addressLocatorPort, customerPersistencePort);
  }

  @Test
  void itShouldThrowsAddressNotInformedExceptionWhenItIsNull() {
    assertThrows(AddressNotInformedException.class, () -> customerService.register(command(VALID_CPF, null)));
  }

  @Test
  void itShouldThrowsInvalidZipCodeExceptionWhenItIsInvalid() {
    assertThrows(InvalidZipCodeException.class, () -> customerService.register(command(VALID_CPF, "123")));
    assertThrows(InvalidZipCodeException.class, () -> customerService.register(command(VALID_CPF, "abcdefgh")));
  }

  @Test
  void itShouldThrowsAddressNotFoundExceptionWhenItIsNotFound() {
    when(addressLocatorPort.findByZipCode(any(ZipCode.class))).thenReturn(new NotFound());

    assertThrows(AddressNotFoundException.class, () -> customerService.register(command(VALID_CPF, VALID_CEP)));
  }

  @Test
  void itShouldThrowsAddressLookupUnavailableExceptionWhenLookupIsDown() {
    when(addressLocatorPort.findByZipCode(any(ZipCode.class))).thenReturn(new Unavailable());

    assertThrows(AddressLookupUnavailableException.class, () -> customerService.register(command(VALID_CPF, VALID_CEP)));
    verify(customerPersistencePort, never()).save(any(Customer.class));
  }

  @Test
  void itShouldRegisterAndReturnTheIdGeneratedByTheDomain() {
    when(addressLocatorPort.findByZipCode(any(ZipCode.class))).thenReturn(new Found(address()));

    CustomerId id = customerService.register(command(VALID_CPF, VALID_CEP));

    var saved = ArgumentCaptor.forClass(Customer.class);
    verify(customerPersistencePort).save(saved.capture());
    assertNotNull(id);
    assertEquals(id, saved.getValue().getId());
    assertEquals("Av. Paulista", saved.getValue().getAddress().street());
  }

  @Test
  void itShouldThrowsCustomerNotFoundExceptionWhenUpdatingUnknownCustomer() {
    var unknown = new CustomerId("unknown");
    when(customerPersistencePort.findById(unknown)).thenReturn(Optional.empty());

    assertThrows(CustomerNotFoundException.class, () -> customerService.update(unknown, command(VALID_CPF, VALID_CEP)));
    verify(customerPersistencePort, never()).save(any(Customer.class));
  }

  @Test
  void itShouldKeepTheIdWhenUpdating() {
    var existing = Customer.builder().name("Maria").taxIdNumber(new TaxIdNumber(VALID_CPF)).address(address()).build();
    when(customerPersistencePort.findById(existing.getId())).thenReturn(Optional.of(existing));
    when(addressLocatorPort.findByZipCode(any(ZipCode.class))).thenReturn(new Found(address()));

    customerService.update(existing.getId(), new CustomerCommand("Maria Silva", VALID_CPF, LocalDate.of(1990, 1, 1), VALID_CEP));

    var saved = ArgumentCaptor.forClass(Customer.class);
    verify(customerPersistencePort).save(saved.capture());
    assertEquals(existing.getId(), saved.getValue().getId());
    assertEquals("Maria Silva", saved.getValue().getName());
  }

  private static CustomerCommand command(String taxIdNumber, String zipCode) {
    return new CustomerCommand("Maria", taxIdNumber, null, zipCode);
  }

  private static Address address() {
    return new Address(new ZipCode(VALID_CEP), "Av. Paulista", "", "Bela Vista", "São Paulo", "SP");
  }
}
