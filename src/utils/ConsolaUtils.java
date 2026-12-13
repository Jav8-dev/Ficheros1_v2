package utils;

import exceptions.EntradaSalidaException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Clase de utilidad para centralizar la lectura y validación de datos
 * introducidos por teclado desde la interfaz de texto.
 */
public class ConsolaUtils {

    // Flujo único de lectura sobre la entrada estándar para evitar problemas con múltiples cierres
    private static final BufferedReader LECTOR = new BufferedReader(new InputStreamReader(System.in));

    /**
     * Lee una línea de texto no vacía desde la consola, mostrando previamente un mensaje.
     *
     * @param mensaje Mensaje que se muestra al usuario para solicitar el dato.
     * @return Cadena de texto introducida por el usuario (sin espacios extremos).
     * @throws EntradaSalidaException Si ocurre un error de E/S o el texto está vacío.
     */
    public static String leerTextoNoVacio(String mensaje) throws EntradaSalidaException {
        System.out.print(mensaje);
        try {
            String linea = LECTOR.readLine();
            if (linea == null) {
                throw new EntradaSalidaException("No se pudo leer la entrada del usuario (fin de flujo).");
            }
            String textoLimpio = linea.trim();
            if (textoLimpio.isEmpty()) {
                throw new EntradaSalidaException("El campo no puede estar vacío.");
            }
            return textoLimpio;
        } catch (IOException e) {
            throw new EntradaSalidaException("Error al leer desde la consola.", e);
        }
    }

    /**
     * Lee un número entero desde la consola, validando que el formato sea correcto.
     *
     * @param mensaje Mensaje que se muestra al usuario para solicitar el número.
     * @return Número entero introducido por el usuario.
     * @throws EntradaSalidaException Si ocurre un error de E/S o el valor no es un entero válido.
     */
    public static int leerEntero(String mensaje) throws EntradaSalidaException {
        String texto = leerTextoNoVacio(mensaje);
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new EntradaSalidaException("Debes introducir un número entero válido.", e);
        }
    }

    /**
     * Lee un número entero comprendido dentro de un rango cerrado [minimo, maximo].
     *
     * @param mensaje Mensaje que se muestra al usuario.
     * @param minimo  Valor mínimo permitido (incluido).
     * @param maximo  Valor máximo permitido (incluido).
     * @return Número entero válido dentro del rango especificado.
     * @throws EntradaSalidaException Si el valor no es un entero o está fuera de rango.
     */
    public static int leerEnteroEnRango(String mensaje, int minimo, int maximo) throws EntradaSalidaException {
        int numero = leerEntero(mensaje);
        if (numero < minimo || numero > maximo) {
            throw new EntradaSalidaException(
                    "El número debe estar comprendido entre " + minimo + " y " + maximo + "."
            );
        }
        return numero;
    }
}
