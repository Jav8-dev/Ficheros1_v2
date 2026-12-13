package utils;

import exceptions.EntradaSalidaException;

import java.util.Scanner;

/**
 * Clase de utilidad que centraliza la lectura de datos por teclado
 * para no repetir codigo de entrada/salida ni validaciones en el Main.
 */
public class MiEntradaSalida {

    // Un unico Scanner sobre la entrada estandar (teclado) para todo el programa
    private static Scanner sc = new Scanner(System.in);

    /**
     * Pide una cadena de texto por pantalla y comprueba que no este vacia.
     *
     * @param mensaje Texto que se muestra al usuario antes de leer.
     * @return El texto introducido sin espacios al principio ni al final.
     * @throws EntradaSalidaException Si el usuario pulsa Enter sin escribir nada.
     */
    public static String leerTexto(String mensaje) throws EntradaSalidaException {
        System.out.print(mensaje);
        // Leemos la linea completa y quitamos espacios sobrantes con trim()
        String texto = sc.nextLine().trim();

        // Si esta vacio lanzamos nuestra excepcion para avisar al usuario
        if (texto.isEmpty()) {
            throw new EntradaSalidaException("No puedes dejar este campo vacio.");
        }

        return texto;
    }

    /**
     * Pide un numero entero por pantalla y controla que no se introduzcan letras.
     *
     * @param mensaje Texto que se muestra al usuario antes de leer.
     * @return El numero entero valido introducido.
     * @throws EntradaSalidaException Si el texto introducido no se puede convertir a entero.
     */
    public static int leerEntero(String mensaje) throws EntradaSalidaException {
        System.out.print(mensaje);
        String texto = sc.nextLine().trim();

        // Intentamos convertir el texto a numero entero; si falla, capturamos NumberFormatException
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new EntradaSalidaException("Tienes que escribir un numero entero.");
        }
    }

    /**
     * Pide un numero entero comprobando que este dentro de un rango [min, max].
     *
     * @param mensaje Texto que se muestra al usuario.
     * @param min     Valor minimo aceptado.
     * @param max     Valor maximo aceptado.
     * @return El numero entero validado dentro del rango.
     * @throws EntradaSalidaException Si no es un entero o esta fuera del rango indicado.
     */
    public static int leerEnteroRango(String mensaje, int min, int max) throws EntradaSalidaException {
        // Reutilizamos leerEntero para no repetir el try-catch de conversion
        int num = leerEntero(mensaje);

        // Comprobamos que el numero este entre el minimo y el maximo permitidos
        if (num < min || num > max) {
            throw new EntradaSalidaException("El numero debe estar entre " + min + " y " + max + ".");
        }

        return num;
    }
}
