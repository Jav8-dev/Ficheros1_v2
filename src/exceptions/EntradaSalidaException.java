package exceptions;

/**
 * Excepcion propia para los errores al leer datos por teclado.
 */
public class EntradaSalidaException extends Exception {

    /**
     * Constructor de la excepcion con un mensaje de error.
     *
     * @param mensaje Mensaje explicando el error.
     */
    public EntradaSalidaException(String mensaje) {
        super(mensaje);
    }
}
