package poc.hexagonal.application.core.customer.application.ports.out;

import poc.hexagonal.application.core.customer.domain.ZipCode;

public interface AddressLocatorPort {
  AddressLocatorResult findByZipCode(ZipCode zipCode);
}
