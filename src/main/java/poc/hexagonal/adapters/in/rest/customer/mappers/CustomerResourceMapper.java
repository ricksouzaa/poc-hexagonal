package poc.hexagonal.adapters.in.rest.customer.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import poc.hexagonal.adapters.in.rest.customer.dtos.request.CustomerRequest;
import poc.hexagonal.adapters.in.rest.customer.dtos.response.CustomerResponse;
import poc.hexagonal.adapters.mappers.ValueObjectMappings;
import poc.hexagonal.application.core.customer.application.ports.in.CustomerCommand;
import poc.hexagonal.application.core.customer.domain.Customer;

@Mapper(componentModel = "spring")
public interface CustomerResourceMapper extends ValueObjectMappings {

  @Mapping(target = "zipCode", source = "address.zipCode")
  CustomerCommand toCommand(CustomerRequest customerRequest);

  CustomerResponse toDto(Customer customer);
}
