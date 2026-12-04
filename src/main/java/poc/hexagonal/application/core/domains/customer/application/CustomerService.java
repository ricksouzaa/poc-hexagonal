package poc.hexagonal.application.core.domains.customer.application;

import poc.hexagonal.application.core.domains.customer.application.ports.in.CustomerServicePort;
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

import java.util.List;

/**
 * Serviço de aplicação: um só, com todos os casos de uso de Customer.
 * Orquestra as portas; as regras do cliente moram no próprio {@link Customer} e nos Value Objects.
 */
public class CustomerService implements CustomerServicePort {

  private final CustomerPersistencePort customerPersistencePort;
  private final AddressLocatorPort      addressLocatorPort;

  public CustomerService(CustomerPersistencePort customerPersistencePort, AddressLocatorPort addressLocatorPort) {
    this.customerPersistencePort = customerPersistencePort;
    this.addressLocatorPort = addressLocatorPort;
  }

  @Override
  public void register(Customer customer) {
    var located = customer.toBuilder()
                          .address(locateAddress(customer.getAddress()))
                          .build();
    customerPersistencePort.save(located);
  }

  @Override
  public void update(String id, Customer customer) {
    findById(id);
    var updated = customer.toBuilder()
                          .id(id)
                          .address(locateAddress(customer.getAddress()))
                          .build();
    customerPersistencePort.save(updated);
  }

  /** O request só traz o CEP; o endereço completo vem da porta de saída. */
  private Address locateAddress(Address informed) {
    return switch (addressLocatorPort.findByZipCode(informed.zipCode())) {
      case Found found             -> found.address();
      case NotFound notFound       -> throw new AddressNotFoundException();
      case Unavailable unavailable -> throw new AddressLocatorUnavailableException();
    };
  }

  @Override
  public void delete(String id) {
    findById(id);
    customerPersistencePort.delete(id);
  }

  @Override
  public Customer findById(String id) {
    return customerPersistencePort.findById(id)
                                  .orElseThrow(CustomerNotFoundException::new);
  }

  @Override
  public List<Customer> findAll() {
    return customerPersistencePort.findAll();
  }
}
