package poc.hexagonal.application.core.domains.customer.domain;

import lombok.Builder;
import lombok.Getter;
import poc.hexagonal.application.core.domains.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.application.core.domains.customer.domain.exceptions.InvalidCustomerNameException;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Modelo de domínio do cliente. Imutável e sem setters.
 * O @Builder fica no construtor, então o build() do Lombok passa pela validação abaixo:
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
    if (name == null || name.isBlank()) {
      throw new InvalidCustomerNameException();
    }
    this.taxIdNumber = CustomerValidator.taxIdNumber(taxIdNumber);
    if (address == null) {
      throw new AddressNotInformedException();
    }
    this.id = id == null ? UUID.randomUUID().toString() : id;
    this.name = name.strip();
    this.birthday = birthday;
    this.address = address;
  }
}
