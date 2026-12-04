package poc.hexagonal.application.core.customer.application.ports.in;

import poc.hexagonal.application.core.customer.domain.Customer;
import poc.hexagonal.application.core.customer.domain.CustomerId;

import java.util.List;

/**
 * Porta de entrada única com todos os casos de uso de Customer.
 * O nome diz o que a porta oferece, não qual classe a implementa.
 */
public interface CustomerUseCases {

  CustomerId register(CustomerCommand command);

  void update(CustomerId id, CustomerCommand command);

  void delete(CustomerId id);

  Customer findById(CustomerId id);

  List<Customer> findAll();

}
