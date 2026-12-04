package poc.hexagonal.core.application.customer.ports.out;

import poc.hexagonal.core.domains.customer.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerPersistencePort {
  void save(Customer customer);

  void delete(String id);

  Optional<Customer> findById(String id);

  List<Customer> findAll();
}
