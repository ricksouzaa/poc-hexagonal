package poc.hexagonal.application.core.exceptions;

/**
 * Raiz das exceções do núcleo. Diz o que aconteceu no negócio, nunca o status HTTP:
 * quem traduz para o protocolo é o adapter de entrada.
 */
public abstract class CoreException extends RuntimeException {
  protected CoreException(String message) {
    super(message);
  }
}
