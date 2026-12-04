package poc.hexagonal.core.domains.customer.application.ports.out;

import poc.hexagonal.core.domains.customer.domain.Address;

public interface AddressLocatorPort {

  /**
   * @throws poc.hexagonal.core.domains.customer.domain.exceptions.AddressNotFoundException
   *         se o CEP não existe
   * @throws poc.hexagonal.core.domains.customer.domain.exceptions.AddressLocatorUnavailableException
   *         se não foi possível consultar (todas as fontes falharam tecnicamente)
   */
  Address findByZipCode(String zipCode);
}
