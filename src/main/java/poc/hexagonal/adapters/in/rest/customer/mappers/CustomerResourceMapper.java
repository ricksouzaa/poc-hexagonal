package poc.hexagonal.adapters.in.rest.customer.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import poc.hexagonal.adapters.in.rest.customer.dtos.request.AddressRequest;
import poc.hexagonal.adapters.in.rest.customer.dtos.request.CustomerRequest;
import poc.hexagonal.adapters.in.rest.customer.dtos.response.AddressResponse;
import poc.hexagonal.adapters.in.rest.customer.dtos.response.CustomerResponse;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.Customer;

@Mapper(componentModel = "spring")
public interface CustomerResourceMapper {

  @Mapping(target = "id", source = "id.value")
  @Mapping(target = "taxIdNumber", source = "taxIdNumber.value")
  CustomerResponse toDto(Customer customer);

  @Mapping(target = "zipCode", source = "zipCode.value")
  AddressResponse toDto(Address address);

  @Mapping(target = "taxIdNumber.value", source = "taxIdNumber")
  Customer toModel(CustomerRequest customerRequest);

  @Mapping(target = "zipCode.value", source = "zipCode")
  Address toModel(AddressRequest addressRequest);
}
