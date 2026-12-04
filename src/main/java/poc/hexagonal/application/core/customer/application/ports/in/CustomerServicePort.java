package poc.hexagonal.application.core.customer.application.ports.in;


import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotFoundException;
import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.application.core.customer.domain.exceptions.CustomerNotFoundException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidTaxIdNumberException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidZipCodeException;
import poc.hexagonal.application.core.customer.domain.Customer;

import java.util.List;

public interface CustomerServicePort {

  void save(Customer customer) throws InvalidTaxIdNumberException, AddressNotFoundException, InvalidZipCodeException, AddressNotInformedException;

  void delete(String id) throws CustomerNotFoundException;

  Customer findById(String id) throws CustomerNotFoundException;

  List<Customer> findAll();

}
