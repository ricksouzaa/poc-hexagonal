package poc.hexagonal.adapters.out.clients.viacep.mappers;

import org.mapstruct.Mapper;
import poc.hexagonal.adapters.mappers.ValueObjectMappings;
import poc.hexagonal.adapters.out.clients.viacep.dtos.ViaCepAddressResponse;
import poc.hexagonal.application.core.customer.domain.Address;

@Mapper(componentModel = "spring")
public interface ViaCepAddressMapper extends ValueObjectMappings {
  Address toModel(ViaCepAddressResponse viaCepAddressResponse);
}
