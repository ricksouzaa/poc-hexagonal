package poc.hexagonal.application.core.domains.customer.application.ports.out;

import poc.hexagonal.application.core.domains.customer.domain.Address;

/**
 * Resultado explícito da busca de endereço. Separa "o CEP não existe" (problema do dado)
 * de "não deu para consultar agora" (problema técnico), que um Optional vazio misturava.
 */
public sealed interface AddressLocatorResult {

  record Found(Address address) implements AddressLocatorResult {}

  record NotFound() implements AddressLocatorResult {}

  record Unavailable() implements AddressLocatorResult {}
}
