package poc.hexagonal.application.core.customer.domain;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Address {
  private String zipCode;
  private String street;
  private String complement;
  private String district;
  private String city;
  private String state;
}
