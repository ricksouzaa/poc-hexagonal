package poc.hexagonal.adapters.out;

import feign.FeignException;
import feign.RetryableException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import poc.hexagonal.adapters.out.clients.brasilapi.BrasilApiCepRestClient;
import poc.hexagonal.adapters.out.clients.brasilapi.mappers.BrasilApiCepMapper;
import poc.hexagonal.adapters.out.clients.viacep.ViaCepRestClient;
import poc.hexagonal.adapters.out.clients.viacep.mappers.ViaCepAddressMapper;
import poc.hexagonal.core.domains.customer.domain.Address;
import poc.hexagonal.core.domains.customer.domain.exceptions.AddressLocatorUnavailableException;
import poc.hexagonal.core.domains.customer.domain.exceptions.AddressNotFoundException;
import poc.hexagonal.core.domains.customer.application.ports.out.AddressLocatorPort;

@Slf4j
@Component
@RequiredArgsConstructor
public class AddressLocatorAdapter implements AddressLocatorPort {

  private final ViaCepRestClient viaCepRestClient;
  private final ViaCepAddressMapper viaCepAddressMapper;
  private final BrasilApiCepRestClient brasilApiCepRestClient;
  private final BrasilApiCepMapper brasilApiCepMapper;

  @Override
  public Address findByZipCode(String zipCode) {
    try {
      var address = resolveViaCep(zipCode).orElseThrow(AddressNotFoundException::new);
      log.debug("cep_provider=viacep");
      return address;
    } catch (FeignException ex) {
      if (!isTechnicalFailure(ex)) {
        throw new AddressNotFoundException();
      }
      if (ex instanceof RetryableException) {
        log.debug("cep_fallback from=viacep to=brasilapi retryable");
      } else {
        log.debug("cep_fallback from=viacep to=brasilapi http_status={}", ex.status());
      }
      return resolveBrasilApi(zipCode);
    }
  }

  private Optional<Address> resolveViaCep(String zipCode) {
    return viaCepRestClient.find(zipCode)
        .filter(r -> !Boolean.TRUE.equals(r.getErro()))
        .filter(r -> r.getZipCode() != null)
        .map(viaCepAddressMapper::toModel);
  }

  private Address resolveBrasilApi(String zipCode) {
    try {
      var address = brasilApiCepRestClient.findByCep(zipCode)
          .filter(r -> r.getCep() != null)
          .map(brasilApiCepMapper::toModel)
          .orElseThrow(AddressNotFoundException::new);
      log.debug("cep_provider=brasilapi");
      return address;
    } catch (FeignException ex) {
      log.debug("cep_provider=brasilapi failed: {}", ex.getMessage());
      if (isTechnicalFailure(ex)) {
        throw new AddressLocatorUnavailableException();
      }
      throw new AddressNotFoundException();
    }
  }

  /** Falhas que justificam a segunda API (ADR 0001). 4xx de cliente exceto 429/403 não acionam fallback. */
  static boolean isTechnicalFailure(FeignException ex) {
    if (ex instanceof RetryableException) {
      return true;
    }
    int status = ex.status();
    if (status == -1) {
      return true;
    }
    if (status == 429 || status == 403) {
      return true;
    }
    return status >= 500;
  }
}
