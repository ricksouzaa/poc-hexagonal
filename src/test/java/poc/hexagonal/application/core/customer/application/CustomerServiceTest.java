package poc.hexagonal.application.core.customer.application;

import static java.util.Optional.of;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import poc.hexagonal.application.core.customer.domain.exceptions.AddressLookupUnavailableException;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotFoundException;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.application.core.customer.domain.exceptions.CustomerNotFoundException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidTaxIdNumberException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidZipCodeException;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.Customer;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorPort;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorResult.Found;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorResult.NotFound;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorResult.Unavailable;
import poc.hexagonal.application.core.customer.application.ports.out.CustomerPersistencePort;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

  @Mock
  private CustomerPersistencePort customerPersistencePort;

  @Mock
  private AddressLocatorPort addressLocatorPort;

  @InjectMocks
  private CustomerService customerService;


  @Test
  void itShouldThrowsInvalidTaxIdNumerExceptionWhenItIsInvalid() {
    Customer customerFirstCase = Customer.builder().build();

    assertThrows(InvalidTaxIdNumberException.class, () -> customerService.register(customerFirstCase));

    Customer customerSecondCase = buildInvalidCustomer();

    assertThrows(InvalidTaxIdNumberException.class, () -> customerService.register(customerSecondCase));
  }

  @Test
  void itShouldThrowsAddressNotInformedExceptionWhenItIsNull() {
    final Customer customer = buildValidCustomer(null);

    assertThrows(AddressNotInformedException.class, () -> customerService.register(customer));
  }

  @Test
  void itShouldThrowsInvalidZipCodeExceptionWhenItIsInvalid() {
    final Customer customerFirstCase = buildValidCustomer(buildInvalidAddressNull());

    assertThrows(InvalidZipCodeException.class, () -> customerService.register(customerFirstCase));

    final Customer customerSecondCase = buildValidCustomer(buildInvalidAddress());

    assertThrows(InvalidZipCodeException.class, () -> customerService.register(customerSecondCase));
  }

  @Test
  void itShouldThrowsAddressNotFoundExceptionWhenItIsNotFound() {
    final Customer customer = buildValidCustomer(buildValidAddress());

    when(addressLocatorPort.findByZipCode(anyString())).thenReturn(new NotFound());

    assertThrows(AddressNotFoundException.class, () -> customerService.register(customer));
  }


  @Test
  void itShouldDoesNotThrowsExceptionWhenAllItIsRight() {
    final Customer customer = buildValidCustomer(buildValidAddress());

    doNothing().when(customerPersistencePort).save(any(Customer.class));
    when(addressLocatorPort.findByZipCode(anyString())).thenReturn(new Found(customer.getAddress()));

    assertDoesNotThrow(() -> customerService.register(customer));
  }

  @Test
  void itShouldThrowsAddressLookupUnavailableExceptionWhenLookupIsDown() {
    final Customer customer = buildValidCustomer(buildValidAddress());

    when(addressLocatorPort.findByZipCode(anyString())).thenReturn(new Unavailable());

    assertThrows(AddressLookupUnavailableException.class, () -> customerService.register(customer));
    verify(customerPersistencePort, never()).save(any(Customer.class));
  }

  @Test
  void itShouldThrowsCustomerNotFoundExceptionWhenUpdatingUnknownCustomer() {
    final Customer customer = buildValidCustomer(buildValidAddress());

    when(customerPersistencePort.findById("unknown")).thenReturn(Optional.empty());

    assertThrows(CustomerNotFoundException.class, () -> customerService.update("unknown", customer));
    verify(customerPersistencePort, never()).save(any(Customer.class));
  }

  @Test
  void itShouldKeepTheIdWhenUpdating() {
    final Customer existing = buildValidCustomer(buildValidAddress());
    final Customer changes  = buildValidCustomer(buildValidAddress());

    when(customerPersistencePort.findById("id-1")).thenReturn(of(existing));
    when(addressLocatorPort.findByZipCode(anyString())).thenReturn(new Found(changes.getAddress()));

    customerService.update("id-1", changes);

    verify(customerPersistencePort).save(changes);
    org.junit.jupiter.api.Assertions.assertEquals("id-1", changes.getId());
  }

  private static Customer buildValidCustomer(Address address) {
    return Customer.builder()
                   .taxIdNumber("12345678901")
                   .address(address)
                   .build();
  }

  private static Customer buildInvalidCustomer() {
    return Customer.builder()
                   .taxIdNumber("1234")
                   .build();
  }

  private static Address buildValidAddress() {
    return Address.builder()
                  .zipCode("12345678")
                  .build();
  }

  private static Address buildInvalidAddressNull() {
    return Address.builder().build();
  }

  private static Address buildInvalidAddress() {
    return Address.builder()
                  .zipCode("123")
                  .build();
  }

}
