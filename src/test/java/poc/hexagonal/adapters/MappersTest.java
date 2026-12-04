package poc.hexagonal.adapters;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import poc.hexagonal.adapters.in.rest.customer.dtos.request.AddressRequest;
import poc.hexagonal.adapters.in.rest.customer.dtos.request.CustomerRequest;
import poc.hexagonal.adapters.in.rest.customer.mappers.CustomerResourceMapper;
import poc.hexagonal.adapters.out.clients.brasilapi.dtos.BrasilApiCepResponse;
import poc.hexagonal.adapters.out.clients.brasilapi.mappers.BrasilApiCepMapper;
import poc.hexagonal.adapters.out.clients.viacep.dtos.ViaCepAddressResponse;
import poc.hexagonal.adapters.out.clients.viacep.mappers.ViaCepAddressMapper;
import poc.hexagonal.adapters.out.persistence.customer.mappers.CustomerEntityMapper;
import poc.hexagonal.application.core.domains.customer.domain.Address;
import poc.hexagonal.application.core.domains.customer.domain.Customer;
import poc.hexagonal.application.core.domains.customer.domain.exceptions.InvalidTaxIdNumberException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Garante que os mappers do MapStruct montam o Customer pelo builder (que valida) e não perdem campos. */
class MappersTest {

  private final CustomerResourceMapper resourceMapper  = Mappers.getMapper(CustomerResourceMapper.class);
  private final CustomerEntityMapper   entityMapper    = Mappers.getMapper(CustomerEntityMapper.class);
  private final ViaCepAddressMapper    viaCepMapper    = Mappers.getMapper(ViaCepAddressMapper.class);
  private final BrasilApiCepMapper     brasilApiMapper = Mappers.getMapper(BrasilApiCepMapper.class);

  @Test
  void requestBecomesAValidCustomerWithOnlyTheZipCode() {
    var customer = resourceMapper.toModel(request("52998224725"));

    assertNotNull(customer.getId());
    assertEquals("Maria", customer.getName());
    assertEquals("52998224725", customer.getTaxIdNumber());
    assertEquals(LocalDate.of(1990, 1, 1), customer.getBirthday());
    assertEquals("01310100", customer.getAddress().zipCode());
  }

  @Test
  void invalidTaxIdNumberIsRejectedWhileMapping() {
    assertThrows(InvalidTaxIdNumberException.class, () -> resourceMapper.toModel(request("12345678901")));
  }

  @Test
  void customerBecomesResponse() {
    var customer = customer();

    var response = resourceMapper.toDto(customer);

    assertEquals(customer.getId(), response.getId());
    assertEquals("52998224725", response.getTaxIdNumber());
    assertEquals("01310100", response.getAddress().getZipCode());
    assertEquals("Av. Paulista", response.getAddress().getStreet());
  }

  @Test
  void entityRoundTripKeepsEverything() {
    var customer = customer();

    var entity = entityMapper.toEntity(customer);
    var back = entityMapper.toModel(entity);

    assertEquals(customer.getId(), entity.getId());
    assertEquals("01310100", entity.getAddress().getZipCode());
    assertEquals(customer.getId(), back.getId());
    assertEquals(customer.getTaxIdNumber(), back.getTaxIdNumber());
    assertEquals(customer.getAddress(), back.getAddress());
  }

  @Test
  void cepProvidersBecomeAddress() {
    var via = new ViaCepAddressResponse();
    via.setZipCode("01310-100");
    via.setStreet("Av. Paulista");
    var br = new BrasilApiCepResponse();
    br.setCep("01310-100");
    br.setNeighborhood("Bela Vista");

    assertEquals("01310100", viaCepMapper.toModel(via).zipCode());
    assertEquals("Av. Paulista", viaCepMapper.toModel(via).street());
    assertEquals("01310100", brasilApiMapper.toModel(br).zipCode());
    assertEquals("Bela Vista", brasilApiMapper.toModel(br).district());
  }

  private static CustomerRequest request(String taxIdNumber) {
    var address = new AddressRequest();
    address.setZipCode("01310100");
    var request = new CustomerRequest();
    request.setName("Maria");
    request.setTaxIdNumber(taxIdNumber);
    request.setBirthday(LocalDate.of(1990, 1, 1));
    request.setAddress(address);
    return request;
  }

  private static Customer customer() {
    return Customer.builder()
                   .name("Maria")
                   .taxIdNumber("52998224725")
                   .address(new Address("01310100", "Av. Paulista", "", "Bela Vista", "São Paulo", "SP"))
                   .build();
  }
}
