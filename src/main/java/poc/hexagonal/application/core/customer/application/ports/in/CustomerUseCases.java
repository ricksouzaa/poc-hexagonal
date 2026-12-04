package poc.hexagonal.application.core.customer.application.ports.in;

import poc.hexagonal.application.core.customer.domain.Customer;

import java.util.List;

/**
 * Porta de entrada única com todos os casos de uso de Customer.
 * O nome diz o que a porta oferece, não qual classe a implementa.
 */
public interface CustomerUseCases {

  void register(Customer customer);

  void update(String id, Customer customer);

  void delete(String id);

  Customer findById(String id);

  List<Customer> findAll();

}
