package poc.hexagonal.adapters.mappers;

import poc.hexagonal.application.core.customer.domain.CustomerId;
import poc.hexagonal.application.core.customer.domain.TaxIdNumber;
import poc.hexagonal.application.core.customer.domain.ZipCode;

/**
 * Conversões entre os Value Objects do domínio e String, usadas pelo MapStruct.
 * Os mappers dos adapters estendem esta interface, e o MapStruct escolhe o método
 * pelo tipo de origem e de destino de cada campo.
 */
public interface ValueObjectMappings {

  default String fromCustomerId(CustomerId id) {
    return id == null ? null : id.value();
  }

  default CustomerId toCustomerId(String value) {
    return value == null ? null : new CustomerId(value);
  }

  default String fromTaxIdNumber(TaxIdNumber taxIdNumber) {
    return taxIdNumber == null ? null : taxIdNumber.value();
  }

  default TaxIdNumber toTaxIdNumber(String value) {
    return value == null ? null : new TaxIdNumber(value);
  }

  default String fromZipCode(ZipCode zipCode) {
    return zipCode == null ? null : zipCode.value();
  }

  default ZipCode toZipCode(String value) {
    return value == null ? null : new ZipCode(value);
  }
}
