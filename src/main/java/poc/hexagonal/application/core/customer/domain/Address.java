package poc.hexagonal.application.core.customer.domain;

import poc.hexagonal.application.core.customer.domain.exceptions.AddressNotInformedException;

/** Value Object: sem identidade própria, imutável, igual quando os valores são iguais. */
public record Address(ZipCode zipCode,
                      String street,
                      String complement,
                      String district,
                      String city,
                      String state) {

  public Address {
    if (zipCode == null) {
      throw new AddressNotInformedException();
    }
  }
}
