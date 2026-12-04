package poc.hexagonal.application.core.customer.application;

import lombok.RequiredArgsConstructor;
import poc.hexagonal.application.core.customer.application.ports.in.CustomerUseCases;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorPort;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorResult.Found;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorResult.NotFound;
import poc.hexagonal.application.core.customer.application.ports.out.AddressLocatorResult.Unavailable;
import poc.hexagonal.application.core.customer.application.ports.out.CustomerPersistencePort;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.Customer;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressLookupUnavailableException;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotFoundException;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.application.core.customer.domain.exceptions.CustomerNotFoundException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidTaxIdNumberException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidZipCodeException;

import java.util.List;

/** Serviço de aplicação: um só, com todos os casos de uso de Customer. Orquestra as portas. */
@RequiredArgsConstructor
public class CustomerService implements CustomerUseCases {

  private final CustomerPersistencePort customerPersistencePort;
  private final AddressLocatorPort      addressLocatorPort;

  @Override
  public void register(Customer customer) {
    validateAndPersist(customer);
  }

  @Override
  public void update(String id, Customer customer) {
    findById(id);
    customer.setId(id);
    validateAndPersist(customer);
  }

  private void validateAndPersist(Customer customer) {
    validateTaxIdNumber(customer.getTaxIdNumber());
    locateAddress(customer);
    customerPersistencePort.save(customer);
  }

  private void locateAddress(Customer customer) {
    validateAddress(customer.getAddress());

    var address = switch (addressLocatorPort.findByZipCode(customer.getAddress().getZipCode())) {
      case Found found             -> found.address();
      case NotFound notFound       -> throw new AddressNotFoundException();
      case Unavailable unavailable -> throw new AddressLookupUnavailableException();
    };

    customer.setAddress(address);
  }

  private static void validateTaxIdNumber(String taxIdNumber) {
    if (taxIdNumber == null || taxIdNumber.length() != 11) {
      throw new InvalidTaxIdNumberException();
    }
  }

  private static void validateAddress(Address address) {
    if (address == null) {
      throw new AddressNotInformedException();
    }
    var zipCode = address.getZipCode();
    if (zipCode == null || zipCode.length() != 8) {
      throw new InvalidZipCodeException();
    }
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
