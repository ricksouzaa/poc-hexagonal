package poc.hexagonal.adapters.out;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import poc.hexagonal.adapters.out.persistence.customer.CustomerRepository;
import poc.hexagonal.adapters.out.persistence.customer.mappers.CustomerEntityMapper;
import poc.hexagonal.application.core.customer.domain.Customer;
import poc.hexagonal.application.core.customer.domain.CustomerId;
import poc.hexagonal.application.core.customer.application.ports.out.CustomerPersistencePort;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CustomerPersistenceAdapter implements CustomerPersistencePort {

  private final CustomerRepository   customerRepository;
  private final CustomerEntityMapper customerEntityMapper;

  @Override
  public void save(Customer customer) {
    customerRepository.save(customerEntityMapper.toEntity(customer));
  }

  @Override
  public void delete(CustomerId id) {
    customerRepository.deleteById(id.value());
  }

  @Override
  public Optional<Customer> findById(CustomerId id) {
    return customerRepository.findById(id.value())
                             .map(customerEntityMapper::toModel);
  }

  @Override
  public List<Customer> findAll() {
    return customerRepository.findAll()
                             .stream()
                             .map(customerEntityMapper::toModel)
                             .toList();
  }
}
