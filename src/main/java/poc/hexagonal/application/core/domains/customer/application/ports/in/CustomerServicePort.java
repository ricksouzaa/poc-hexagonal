package poc.hexagonal.application.core.domains.customer.application.ports.in;

import poc.hexagonal.application.core.domains.customer.domain.Customer;

import java.util.List;

/** Porta de entrada única com todos os casos de uso de Customer. */
public interface CustomerServicePort {

  void register(Customer customer);

  void update(String id, Customer customer);

  void delete(String id);

  Customer findById(String id);

  List<Customer> findAll();

}
