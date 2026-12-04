package poc.hexagonal.adapters.out.persistence.customer.mappers;

import org.springframework.stereotype.Component;
import poc.hexagonal.adapters.out.persistence.customer.entities.AddressEmbeddable;
import poc.hexagonal.adapters.out.persistence.customer.entities.CustomerEntity;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.Customer;
import poc.hexagonal.application.core.customer.domain.CustomerId;
import poc.hexagonal.application.core.customer.domain.TaxIdNumber;
import poc.hexagonal.application.core.customer.domain.ZipCode;

/** Traduz entre o agregado e o modelo JPA. A volta reconstrói pelo builder, passando o id. */
@Component
public class CustomerEntityMapper {

  public CustomerEntity toEntity(Customer customer) {
    var entity = new CustomerEntity();
    entity.setId(customer.getId().value());
    entity.setName(customer.getName());
    entity.setTaxIdNumber(customer.getTaxIdNumber().value());
    entity.setBirthday(customer.getBirthday());
    entity.setAddress(toEmbeddable(customer.getAddress()));
    return entity;
  }

  public Customer toModel(CustomerEntity entity) {
    return Customer.builder()
                   .id(new CustomerId(entity.getId()))
                   .name(entity.getName())
                   .taxIdNumber(new TaxIdNumber(entity.getTaxIdNumber()))
                   .birthday(entity.getBirthday())
                   .address(toAddress(entity.getAddress()))
                   .build();
  }

  private static AddressEmbeddable toEmbeddable(Address address) {
    var embeddable = new AddressEmbeddable();
    embeddable.setZipCode(address.zipCode().value());
    embeddable.setStreet(address.street());
    embeddable.setComplement(address.complement());
    embeddable.setDistrict(address.district());
    embeddable.setCity(address.city());
    embeddable.setState(address.state());
    return embeddable;
  }

  private static Address toAddress(AddressEmbeddable embeddable) {
    return new Address(new ZipCode(embeddable.getZipCode()),
                       embeddable.getStreet(),
                       embeddable.getComplement(),
                       embeddable.getDistrict(),
                       embeddable.getCity(),
                       embeddable.getState());
  }
}
