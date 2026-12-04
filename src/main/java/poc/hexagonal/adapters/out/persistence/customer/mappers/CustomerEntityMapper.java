package poc.hexagonal.adapters.out.persistence.customer.mappers;

import org.mapstruct.Mapper;
import poc.hexagonal.adapters.mappers.ValueObjectMappings;
import poc.hexagonal.adapters.out.persistence.customer.entities.AddressEmbeddable;
import poc.hexagonal.adapters.out.persistence.customer.entities.CustomerEntity;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.Customer;

/**
 * Na volta (entity → domínio), o MapStruct detecta Customer.builder() e usa o builder,
 * então o build() valida o agregado reconstruído.
 */
@Mapper(componentModel = "spring")
public interface CustomerEntityMapper extends ValueObjectMappings {

  CustomerEntity toEntity(Customer customer);

  Customer toModel(CustomerEntity customerEntity);

  AddressEmbeddable toEmbeddable(Address address);

  Address toAddress(AddressEmbeddable addressEmbeddable);
}
