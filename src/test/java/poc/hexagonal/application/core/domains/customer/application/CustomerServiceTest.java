package poc.hexagonal.application.core.domains.customer.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import poc.hexagonal.application.core.domains.customer.application.ports.out.AddressLocatorPort;
import poc.hexagonal.application.core.domains.customer.application.ports.out.AddressLocatorResult.Found;
import poc.hexagonal.application.core.domains.customer.application.ports.out.AddressLocatorResult.NotFound;
import poc.hexagonal.application.core.domains.customer.application.ports.out.AddressLocatorResult.Unavailable;
import poc.hexagonal.application.core.domains.customer.application.ports.out.CustomerPersistencePort;
import poc.hexagonal.application.core.domains.customer.domain.Address;
import poc.hexagonal.application.core.domains.customer.domain.Customer;
import poc.hexagonal.application.core.domains.customer.domain.exceptions.AddressLocatorUnavailableException;
import poc.hexagonal.application.core.domains.customer.domain.exceptions.AddressNotFoundException;
import poc.hexagonal.application.core.domains.customer.domain.exceptions.CustomerNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Regras de formato (CPF, CEP, campos obrigatórios) são do domínio e ficam no CustomerTest.
 * Aqui só a orquestração: consulta do CEP, persistência e update.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

  private static final String CEP = "01310100";

  @Mock
  private CustomerPersistencePort customerPersistencePort;

  @Mock
  private AddressLocatorPort addressLocatorPort;

  @InjectMocks
  private CustomerService customerService;

  @Test
  void itShouldThrowsAddressNotFoundExceptionWhenItIsNotFound() {
    when(addressLocatorPort.findByZipCode(CEP)).thenReturn(new NotFound());

    assertThrows(AddressNotFoundException.class, () -> customerService.register(customerFromRequest("Maria")));
    verify(customerPersistencePort, never()).save(any(Customer.class));
  }

  @Test
  void itShouldThrowsAddressLocatorUnavailableExceptionWhenLookupIsDown() {
    when(addressLocatorPort.findByZipCode(CEP)).thenReturn(new Unavailable());

    assertThrows(AddressLocatorUnavailableException.class, () -> customerService.register(customerFromRequest("Maria")));
    verify(customerPersistencePort, never()).save(any(Customer.class));
  }

  @Test
  void itShouldRegisterWithTheLocatedAddressAndKeepTheId() {
    var fromRequest = customerFromRequest("Maria");
    when(addressLocatorPort.findByZipCode(CEP)).thenReturn(new Found(fullAddress()));

    customerService.register(fromRequest);

    var saved = ArgumentCaptor.forClass(Customer.class);
    verify(customerPersistencePort).save(saved.capture());
    assertEquals(fromRequest.getId(), saved.getValue().getId());
    assertEquals("Av. Paulista", saved.getValue().getAddress().street());
  }

  @Test
  void itShouldThrowsCustomerNotFoundExceptionWhenUpdatingUnknownCustomer() {
    when(customerPersistencePort.findById("unknown")).thenReturn(Optional.empty());

    assertThrows(CustomerNotFoundException.class, () -> customerService.update("unknown", customerFromRequest("Maria")));
    verify(customerPersistencePort, never()).save(any(Customer.class));
  }

  @Test
  void itShouldUpdateKeepingThePathIdAndTheLocatedAddress() {
    var stored = customerFromRequest("Maria").toBuilder().address(fullAddress()).build();
    when(customerPersistencePort.findById(stored.getId())).thenReturn(Optional.of(stored));
    when(addressLocatorPort.findByZipCode(CEP)).thenReturn(new Found(fullAddress()));

    customerService.update(stored.getId(), customerFromRequest("Maria Silva"));

    var saved = ArgumentCaptor.forClass(Customer.class);
    verify(customerPersistencePort).save(saved.capture());
    assertEquals(stored.getId(), saved.getValue().getId());
    assertEquals("Maria Silva", saved.getValue().getName());
    assertEquals("Av. Paulista", saved.getValue().getAddress().street());
  }

  /** Como o mapper REST entrega: endereço só com o CEP. */
  private static Customer customerFromRequest(String name) {
    return Customer.builder()
                   .name(name)
                   .taxIdNumber("52998224725")
                   .address(new Address(CEP, null, null, null, null, null))
                   .build();
  }

  private static Address fullAddress() {
    return new Address(CEP, "Av. Paulista", "", "Bela Vista", "São Paulo", "SP");
  }
}
