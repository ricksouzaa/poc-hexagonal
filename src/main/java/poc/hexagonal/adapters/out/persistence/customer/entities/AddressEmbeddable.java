package poc.hexagonal.adapters.out.persistence.customer.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

/** Endereço gravado como colunas da própria tabela customer: é valor, não entidade. */
@Data
@Embeddable
public class AddressEmbeddable {

  @Column(name = "zip_code", length = 8)
  private String zipCode;
  private String street;
  private String complement;
  private String district;
  private String city;
  @Column(length = 2)
  private String state;

}
