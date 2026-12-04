package poc.hexagonal.core.application.customer.ports.out;

import poc.hexagonal.core.domains.customer.Address;

public interface AddressLocatorPort {

  /**
   * @throws poc.hexagonal.core.domains.customer.exceptions.AddressNotFoundException
   *         se o CEP não existe
   * @throws poc.hexagonal.core.domains.customer.exceptions.AddressLocatorUnavailableException
   *         se não foi possível consultar (todas as fontes falharam tecnicamente)
   */
  Address findByZipCode(String zipCode);
}
