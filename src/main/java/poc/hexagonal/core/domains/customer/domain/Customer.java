package poc.hexagonal.core.domains.customer.domain;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Modelo de domínio do cliente. Imutável e sem setters.
 * O @Builder fica no construtor, então o build() do Lombok passa pelo CustomerValidator:
 * se o build termina, o Customer é válido. Atualizar é gerar outra instância com toBuilder().
 */
@Getter
public final class Customer {

  private final String    id;
  private final String    name;
  private final String    taxIdNumber;
  private final LocalDate birthday;
  private final Address   address;

  @Builder(toBuilder = true)
  private Customer(String id, String name, String taxIdNumber, LocalDate birthday, Address address) {
    this.id = id == null ? UUID.randomUUID().toString() : id;
    this.name = CustomerValidator.name(name);
    this.taxIdNumber = CustomerValidator.taxIdNumber(taxIdNumber);
    this.birthday = birthday;
    this.address = CustomerValidator.address(address);
  }
}
