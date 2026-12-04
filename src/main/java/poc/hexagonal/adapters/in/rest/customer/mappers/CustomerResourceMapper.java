package poc.hexagonal.adapters.in.rest.customer.mappers;

import org.springframework.stereotype.Component;
import poc.hexagonal.adapters.in.rest.customer.dtos.request.CustomerRequest;
import poc.hexagonal.adapters.in.rest.customer.dtos.response.AddressResponse;
import poc.hexagonal.adapters.in.rest.customer.dtos.response.CustomerResponse;
import poc.hexagonal.application.core.customer.application.ports.in.CustomerCommand;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.Customer;

/** Traduz o JSON da API para o comando do núcleo e o agregado de volta para JSON. */
@Component
public class CustomerResourceMapper {

  public CustomerCommand toCommand(CustomerRequest request) {
    var zipCode = request.getAddress() == null ? null : request.getAddress().getZipCode();
    return new CustomerCommand(request.getName(), request.getTaxIdNumber(), request.getBirthday(), zipCode);
  }

  public CustomerResponse toDto(Customer customer) {
    return new CustomerResponse(customer.getId().value(),
                                customer.getName(),
                                customer.getTaxIdNumber().value(),
                                customer.getBirthday(),
                                toDto(customer.getAddress()));
  }

  private static AddressResponse toDto(Address address) {
    return new AddressResponse(address.zipCode().value(),
                               address.street(),
                               address.complement(),
                               address.district(),
                               address.city(),
                               address.state());
  }
}
