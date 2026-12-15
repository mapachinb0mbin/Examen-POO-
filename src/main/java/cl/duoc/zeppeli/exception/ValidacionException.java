package cl.duoc.zeppeli.exception;

/**
 * Excepción verificada para errores de validación de reglas de negocio y datos de entrada.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String message) {
        super(message);
    }
}
