package poc.hexagonal.application.core.customer.domain;

import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotInformedException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidCustomerNameException;
import poc.hexagonal.application.core.customer.domain.exceptions.InvalidTaxIdNumberException;

import java.time.LocalDate;

/**
 * Raiz do agregado Customer. Só nasce válido e só muda por métodos com nome de negócio;
 * não há setters públicos.
 */
public final class Customer {

  private final CustomerId id;
  private String           name;
  private TaxIdNumber      taxIdNumber;
  private LocalDate        birthday;
  private Address          address;

  private Customer(CustomerId id, String name, TaxIdNumber taxIdNumber, LocalDate birthday, Address address) {
    this.id = id;
    apply(name, taxIdNumber, birthday, address);
  }

  /** Cadastro de um cliente novo: a identidade é gerada aqui. */
  public static Customer register(String name, TaxIdNumber taxIdNumber, LocalDate birthday, Address address) {
    return new Customer(CustomerId.generate(), name, taxIdNumber, birthday, address);
  }

  /** Reconstrução de um cliente já existente, usada pelos adapters de persistência. */
  public static Customer restore(CustomerId id, String name, TaxIdNumber taxIdNumber, LocalDate birthday, Address address) {
    return new Customer(id, name, taxIdNumber, birthday, address);
  }

  /** Atualização cadastral: as mesmas invariantes do cadastro valem aqui. */
  public void update(String name, TaxIdNumber taxIdNumber, LocalDate birthday, Address address) {
    apply(name, taxIdNumber, birthday, address);
  }

  private void apply(String name, TaxIdNumber taxIdNumber, LocalDate birthday, Address address) {
    if (name == null || name.isBlank()) {
      throw new InvalidCustomerNameException();
    }
    if (taxIdNumber == null) {
      throw new InvalidTaxIdNumberException();
    }
    if (address == null) {
      throw new AddressNotInformedException();
    }
    this.name = name.strip();
    this.taxIdNumber = taxIdNumber;
    this.birthday = birthday;
    this.address = address;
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
}
