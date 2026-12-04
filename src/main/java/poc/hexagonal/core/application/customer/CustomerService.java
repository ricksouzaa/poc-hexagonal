package poc.hexagonal.core.application.customer;

import lombok.RequiredArgsConstructor;
import poc.hexagonal.core.application.customer.ports.in.CustomerServicePort;
import poc.hexagonal.core.application.customer.ports.out.AddressLocatorPort;
import poc.hexagonal.core.application.customer.ports.out.CustomerPersistencePort;
import poc.hexagonal.core.domains.customer.Address;
import poc.hexagonal.core.domains.customer.Customer;
import poc.hexagonal.core.domains.customer.exceptions.CustomerNotFoundException;

import java.util.List;

/**
 * Serviço de aplicação: um só, com todos os casos de uso de Customer.
 * Orquestra as portas; as regras do cliente moram no próprio {@link Customer} e nos Value Objects.
 */
@RequiredArgsConstructor
public class CustomerService implements CustomerServicePort {

  private final CustomerPersistencePort customerPersistencePort;
  private final AddressLocatorPort      addressLocatorPort;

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
    return addressLocatorPort.findByZipCode(informed.zipCode());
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
