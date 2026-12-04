package poc.hexagonal.adapters.out.clients.viacep.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import poc.hexagonal.adapters.out.clients.viacep.dtos.ViaCepAddressResponse;
import poc.hexagonal.application.core.customer.domain.Address;

@Mapper(componentModel = "spring")
public interface ViaCepAddressMapper {

  @Mapping(target = "zipCode.value", source = "zipCode")
  Address toModel(ViaCepAddressResponse viaCepAddressResponse);
}
