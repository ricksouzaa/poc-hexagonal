package poc.hexagonal.application.core.customer.application.ports.out;

public interface AddressLocatorPort {
  AddressLocatorResult findByZipCode(String zipCode);
}
