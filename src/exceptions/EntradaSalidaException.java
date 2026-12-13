package exceptions;

/**
 * Excepción personalizada para gestionar errores en la lectura de datos
 * introducidos por el usuario a través de la consola.
 */
public class EntradaSalidaException extends Exception {

    /**
     * Construye una nueva excepción con un mensaje descriptivo del error.
     *
     * @param mensaje Descripción del error de entrada/salida.
     */
    public EntradaSalidaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Construye una nueva excepción con un mensaje descriptivo y la causa original.
     *
     * @param mensaje Descripción del error de entrada/salida.
     * @param causa   Excepción original que provocó el fallo.
     */
    public EntradaSalidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
