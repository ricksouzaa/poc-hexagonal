package poc.hexagonal.application.core.customer.application.ports.in;

import poc.hexagonal.application.core.customer.domain.Customer;

import java.util.List;

public interface CustomerServicePort {

  void save(Customer customer);

  void delete(String id);

  Customer findById(String id);

  List<Customer> findAll();

}
