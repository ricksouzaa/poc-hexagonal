package poc.hexagonal.application.core.domains.customer.application.ports.out;

public interface AddressLocatorPort {
  AddressLocatorResult findByZipCode(String zipCode);
}
