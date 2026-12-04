package poc.hexagonal.adapters.out.persistence.customer.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import poc.hexagonal.adapters.out.persistence.customer.entities.AddressEmbeddable;
import poc.hexagonal.adapters.out.persistence.customer.entities.CustomerEntity;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.Customer;

/** Na volta, o MapStruct monta o Customer pelo builder do domínio, então o build() valida. */
@Mapper(componentModel = "spring")
public interface CustomerEntityMapper {

  @Mapping(target = "id", source = "id.value")
  @Mapping(target = "taxIdNumber", source = "taxIdNumber.value")
  CustomerEntity toEntity(Customer customer);

  @Mapping(target = "zipCode", source = "zipCode.value")
  AddressEmbeddable toEntity(Address address);

  @Mapping(target = "id.value", source = "id")
  @Mapping(target = "taxIdNumber.value", source = "taxIdNumber")
  Customer toModel(CustomerEntity customerEntity);

  @Mapping(target = "zipCode.value", source = "zipCode")
  Address toModel(AddressEmbeddable addressEmbeddable);
}
