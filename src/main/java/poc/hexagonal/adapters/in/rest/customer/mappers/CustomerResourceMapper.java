package poc.hexagonal.adapters.in.rest.customer.mappers;

import org.mapstruct.Mapper;
import poc.hexagonal.adapters.in.rest.customer.dtos.request.CustomerRequest;
import poc.hexagonal.adapters.in.rest.customer.dtos.response.CustomerResponse;
import poc.hexagonal.adapters.mappers.ValueObjectMappings;
import poc.hexagonal.application.core.customer.domain.Customer;

@Mapper(componentModel = "spring")
public interface CustomerResourceMapper extends ValueObjectMappings {
  CustomerResponse toDto(Customer customer);

  Customer toModel(CustomerRequest customerRequest);
}
