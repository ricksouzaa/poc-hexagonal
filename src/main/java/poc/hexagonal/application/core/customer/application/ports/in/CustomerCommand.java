package poc.hexagonal.application.core.customer.application.ports.in;

import java.time.LocalDate;

/**
 * Dados de entrada dos casos de uso de cadastro e atualização. Valores crus: quem os
 * transforma em Value Objects (e portanto valida) é o núcleo.
 */
public record CustomerCommand(String name,
                              String taxIdNumber,
                              LocalDate birthday,
                              String zipCode) {
}
