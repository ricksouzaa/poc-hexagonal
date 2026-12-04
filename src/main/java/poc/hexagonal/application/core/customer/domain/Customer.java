package poc.hexagonal.application.core.customer.domain;

import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidCustomerNameException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidTaxIdNumberException;

import java.time.LocalDate;

/**
 * Raiz do agregado Customer. Imutável: só nasce pelo {@link Builder}, cujo {@code build()}
 * valida as invariantes. Atualizar é gerar uma nova instância com {@link #toBuilder()}.
 */
public final class Customer {

  private final CustomerId  id;
  private final String      name;
  private final TaxIdNumber taxIdNumber;
  private final LocalDate   birthday;
  private final Address     address;

  private Customer(Builder builder) {
    this.id = builder.id;
    this.name = builder.name.strip();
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

  public CustomerId getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public TaxIdNumber getTaxIdNumber() {
    return taxIdNumber;
  }

  public LocalDate getBirthday() {
    return birthday;
  }

  public Address getAddress() {
    return address;
  }

  public static final class Builder {

    private CustomerId  id;
    private String      name;
    private TaxIdNumber taxIdNumber;
    private LocalDate   birthday;
    private Address     address;

    private Builder() {
    }

    /** Só para reconstruir um cliente existente (persistência). Sem id, o build gera um novo. */
    public Builder id(CustomerId id) {
      this.id = id;
      return this;
    }

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder taxIdNumber(TaxIdNumber taxIdNumber) {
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

    /** Valida tudo de uma vez: se o build termina, o Customer é válido. */
    public Customer build() {
      if (name == null || name.isBlank()) {
        throw new InvalidCustomerNameException();
      }
      if (taxIdNumber == null) {
        throw new InvalidTaxIdNumberException();
      }
      if (address == null) {
        throw new AddressNotInformedException();
      }
      if (id == null) {
        id = CustomerId.generate();
      }
      return new Customer(this);
    }
  }
}
