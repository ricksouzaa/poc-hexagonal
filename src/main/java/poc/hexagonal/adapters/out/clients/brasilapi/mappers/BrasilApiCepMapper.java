package poc.hexagonal.adapters.out.clients.brasilapi.mappers;

import org.springframework.stereotype.Component;
import poc.hexagonal.adapters.out.clients.brasilapi.dtos.BrasilApiCepResponse;
import poc.hexagonal.application.core.customer.domain.Address;
import poc.hexagonal.application.core.customer.domain.ZipCode;

@Component
public class BrasilApiCepMapper {
  public Address toModel(BrasilApiCepResponse response) {
    return new Address(new ZipCode(response.getCep()),
                       response.getStreet(),
                       "",
                       response.getNeighborhood(),
                       response.getCity(),
                       response.getState());
  }
}
