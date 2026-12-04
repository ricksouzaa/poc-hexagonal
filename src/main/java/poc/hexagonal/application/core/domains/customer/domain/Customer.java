package poc.hexagonal.application.core.domains.customer.domain;

import poc.hexagonal.application.core.domains.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.application.core.domains.customer.domain.exceptions.InvalidCustomerNameException;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Modelo de domínio do cliente. Imutável: só nasce pelo {@link Builder}, e o {@code build()}
 * valida todos os atributos. Atualizar é gerar uma nova instância com {@link #toBuilder()}.
 */
public final class Customer {

  private final String    id;
  private final String    name;
  private final String    taxIdNumber;
  private final LocalDate birthday;
  private final Address   address;

  private Customer(Builder builder) {
    this.id = builder.id;
    this.name = builder.name;
    this.taxIdNumber = builder.taxIdNumber;
    this.birthday = builder.birthday;
    this.address = builder.address;
  }

  public static Builder builder() {
    return new Builder();
  }

  /** Ponto de partida para uma alteração: mantém o id e os dados atuais. */
  public Builder toBuilder() {
    return new Builder()
        .id(id)
        .name(name)
        .taxIdNumber(taxIdNumber)
        .birthday(birthday)
        .address(address);
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getTaxIdNumber() {
    return taxIdNumber;
  }

  public LocalDate getBirthday() {
    return birthday;
  }

  public Address getAddress() {
    return address;
  }

  public static final class Builder {

    private String    id;
    private String    name;
    private String    taxIdNumber;
    private LocalDate birthday;
    private Address   address;

    private Builder() {
    }

    /** Sem id, o build() gera um novo (cadastro). Com id, reconstrói um cliente existente. */
    public Builder id(String id) {
      this.id = id;
      return this;
    }

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder taxIdNumber(String taxIdNumber) {
      this.taxIdNumber = taxIdNumber;
      return this;
    }

    public Builder birthday(LocalDate birthday) {
      this.birthday = birthday;
      return this;
    }

    public Builder address(Address address) {
      this.address = address;
      return this;
    }

    /** Valida os atributos crus de uma vez: se o build termina, o Customer é válido. */
    public Customer build() {
      if (name == null || name.isBlank()) {
        throw new InvalidCustomerNameException();
      }
      name = name.strip();
      taxIdNumber = CustomerValidator.taxIdNumber(taxIdNumber);
      if (address == null) {
        throw new AddressNotInformedException();
      }
      if (id == null) {
        id = UUID.randomUUID().toString();
      }
      return new Customer(this);
    }
  }
}
