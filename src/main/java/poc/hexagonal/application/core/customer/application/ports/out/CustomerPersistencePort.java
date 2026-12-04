package poc.hexagonal.application.core.customer.application.ports.out;

import poc.hexagonal.application.core.customer.domain.Customer;
import poc.hexagonal.application.core.customer.domain.CustomerId;

import java.util.List;
import java.util.Optional;

public interface CustomerPersistencePort {
  void save(Customer customer);

  void delete(CustomerId id);

  Optional<Customer> findById(CustomerId id);

  List<Customer> findAll();
}
