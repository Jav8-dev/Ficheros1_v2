package exceptions;

/**
 * Excepcion propia para los errores al trabajar con el fichero de la base de datos.
 */
public class BbddException extends Exception {

    /**
     * Constructor de la excepcion con un mensaje de error.
     *
     * @param mensaje Mensaje explicando el error.
     */
    public BbddException(String mensaje) {
        super(mensaje);
    }
}
