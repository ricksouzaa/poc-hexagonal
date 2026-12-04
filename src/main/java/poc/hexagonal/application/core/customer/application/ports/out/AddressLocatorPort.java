package poc.hexagonal.application.core.customer.application.ports.out;

import poc.hexagonal.application.core.customer.domain.Address;

import java.util.Optional;

public interface AddressLocatorPort {
  Optional<Address> findByZipCode(String zipCode);
}
