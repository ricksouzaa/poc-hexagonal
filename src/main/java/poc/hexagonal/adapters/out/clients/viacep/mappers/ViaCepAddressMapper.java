package poc.hexagonal.adapters.out.clients.viacep.mappers;

import org.springframework.stereotype.Component;
import poc.hexagonal.adapters.out.clients.viacep.dtos.ViaCepAddressResponse;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.ZipCode;

@Component
public class ViaCepAddressMapper {
  public Address toModel(ViaCepAddressResponse response) {
    return new Address(new ZipCode(response.getZipCode()),
                       response.getStreet(),
                       response.getComplement(),
                       response.getDistrict(),
                       response.getCity(),
                       response.getState());
  }
}
