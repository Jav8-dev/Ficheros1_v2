package utils;

import exceptions.EntradaSalidaException;

import java.util.Scanner;

/**
 * Clase con metodos sencillos para pedir datos por teclado al usuario.
 */
public class MiEntradaSalida {

    // Scanner para leer lo que escribe el usuario en la consola
    private static Scanner sc = new Scanner(System.in);

    /**
     * Pide un texto por pantalla y comprueba que no este vacio.
     *
     * @param mensaje Texto que se muestra al usuario.
     * @return La cadena escrita por el usuario.
     * @throws EntradaSalidaException Si el usuario deja el campo vacio.
     */
    public static String leerTexto(String mensaje) throws EntradaSalidaException {
        System.out.print(mensaje);
        String texto = sc.nextLine().trim();

        if (texto.isEmpty()) {
            throw new EntradaSalidaException("No puedes dejar este campo vacio.");
        }

        return texto;
    }

    /**
     * Pide un numero entero por pantalla y controla que no metan letras.
     *
     * @param mensaje Texto que se muestra al usuario.
     * @return El numero entero introducido.
     * @throws EntradaSalidaException Si lo introducido no es un numero entero.
     */
    public static int leerEntero(String mensaje) throws EntradaSalidaException {
        System.out.print(mensaje);
        String texto = sc.nextLine().trim();

        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new EntradaSalidaException("Tienes que escribir un numero entero.");
        }
    }

    /**
     * Pide un numero entero entre un minimo y un maximo.
     *
     * @param mensaje Texto que se muestra al usuario.
     * @param min     Numero minimo permitido.
     * @param max     Numero maximo permitido.
     * @return El numero entero dentro del rango.
     * @throws EntradaSalidaException Si no es un numero o esta fuera de rango.
     */
    public static int leerEnteroRango(String mensaje, int min, int max) throws EntradaSalidaException {
        int num = leerEntero(mensaje);

        if (num < min || num > max) {
            throw new EntradaSalidaException("El numero debe estar entre " + min + " y " + max + ".");
        }

        return num;
    }
}
