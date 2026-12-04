package poc.hexagonal.application.core.customer.domain;

import java.util.Objects;
import java.util.UUID;

/** Identidade do cliente. Nasce no domínio, antes de qualquer banco. */
public record CustomerId(String value) {

  public CustomerId {
    Objects.requireNonNull(value, "customer id is required");
  }

  public static CustomerId generate() {
    return new CustomerId(UUID.randomUUID().toString());
  }
}
