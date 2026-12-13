package exceptions;

/**
 * Excepción personalizada para controlar los errores derivados de las
 * operaciones sobre el fichero de base de datos o la importación de datos.
 */
public class BbddException extends Exception {

    /**
     * Construye una nueva excepción con un mensaje descriptivo del error.
     *
     * @param mensaje Descripción del error producido.
     */
    public BbddException(String mensaje) {
        super(mensaje);
    }

    /**
     * Construye una nueva excepción con un mensaje descriptivo y la causa original.
     *
     * @param mensaje Descripción del error producido.
     * @param causa   Excepción original que provocó el fallo.
     */
    public BbddException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
