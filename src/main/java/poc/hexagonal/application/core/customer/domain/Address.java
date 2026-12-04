package poc.hexagonal.application.core.customer.domain;

/** Imutável. O CEP é validado e normalizado para só dígitos ao criar o endereço. */
public record Address(String zipCode,
                      String street,
                      String complement,
                      String district,
                      String city,
                      String state) {

  public Address {
    zipCode = CustomerValidator.zipCode(zipCode);
  }
}
