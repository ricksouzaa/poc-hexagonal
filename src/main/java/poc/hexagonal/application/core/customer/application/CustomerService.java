package poc.hexagonal.application.core.customer.application;

import poc.hexagonal.application.core.customer.application.ports.in.CustomerCommand;
import poc.hexagonal.application.core.customer.application.ports.in.CustomerServicePort;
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
  public CustomerId register(CustomerCommand command) {
    var customer = Customer.builder()
                           .name(command.name())
                           .taxIdNumber(new TaxIdNumber(command.taxIdNumber()))
                           .birthday(command.birthday())
                           .address(locateAddress(command.zipCode()))
                           .build();
    customerPersistencePort.save(customer);
    return customer.getId();
  }

  @Override
  public void update(CustomerId id, CustomerCommand command) {
    var updated = findById(id).toBuilder()
                              .name(command.name())
                              .taxIdNumber(new TaxIdNumber(command.taxIdNumber()))
                              .birthday(command.birthday())
                              .address(locateAddress(command.zipCode()))
                              .build();
    customerPersistencePort.save(updated);
  }

  private Address locateAddress(String zipCode) {
    if (zipCode == null) {
      throw new AddressNotInformedException();
    }
    return switch (addressLocatorPort.findByZipCode(new ZipCode(zipCode))) {
      case Found found             -> found.address();
      case NotFound notFound       -> throw new AddressNotFoundException();
      case Unavailable unavailable -> throw new AddressLookupUnavailableException();
    };
  }

  @Override
  public void delete(CustomerId id) {
    findById(id);
    customerPersistencePort.delete(id);
  }

  @Override
  public Customer findById(CustomerId id) {
    return customerPersistencePort.findById(id)
                                  .orElseThrow(CustomerNotFoundException::new);
  }

  @Override
  public List<Customer> findAll() {
    return customerPersistencePort.findAll();
  }
}
