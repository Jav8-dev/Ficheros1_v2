import exceptions.BbddException;
import exceptions.EntradaSalidaException;
import service.GestorBBDD;
import utils.ConsolaUtils;

import java.util.List;

/**
 * Clase principal que proporciona la interfaz de texto para gestionar
 * la base de datos de vehículos almacenada en un fichero de longitud fija.
 */
public class Main {

    private static final String RUTA_BBDD = "bbdd.dat";
    private static final String RUTA_CSV_POR_DEFECTO = "BBDD_Coches.csv";

    /**
     * Punto de entrada de la aplicación. Ejecuta el bucle principal del menú
     * controlando todas las excepciones que puedan producirse.
     *
     * @param args Argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        boolean ejecutando = true;

        while (ejecutando) {
            try {
                mostrarMenu();
                int opcion = ConsolaUtils.leerEnteroEnRango("Selecciona una opción (1-7): ", 1, 7);
                ejecutando = procesarOpcion(opcion);
            } catch (BbddException | EntradaSalidaException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                // Red de seguridad ante cualquier error inesperado
                System.out.println("Se ha producido un error inesperado: " + e.getMessage());
            }
        }

        System.out.println("Programa finalizado. ¡Hasta pronto!");
    }

    /**
     * Muestra por consola el menú principal de opciones disponibles.
     */
    private static void mostrarMenu() {
        System.out.println("\n=== GESTIÓN DE BASE DE DATOS DE COCHES ===");
        System.out.println("1. Cargar información desde fichero CSV");
        System.out.println("2. Insertar un coche en una posición concreta");
        System.out.println("3. Ordenar el fichero por matrícula");
        System.out.println("4. Borrar un registro (por matrícula o por posición)");
        System.out.println("5. Modificar el registro de una posición dada");
        System.out.println("6. Mostrar todos los registros");
        System.out.println("7. Salir");
    }

    /**
     * Ejecuta la acción correspondiente a la opción elegida por el usuario.
     *
     * @param opcion Número de opción seleccionada (1-7).
     * @return {@code true} si el programa debe continuar, {@code false} si debe salir.
     * @throws BbddException          Si ocurre un error en la operación sobre la base de datos.
     * @throws EntradaSalidaException Si ocurre un error al leer los datos introducidos por consola.
     */
    private static boolean procesarOpcion(int opcion) throws BbddException, EntradaSalidaException {
        switch (opcion) {
            case 1 -> cargarDesdeCsv();
            case 2 -> insertarCoche();
            case 3 -> ordenarRegistros();
            case 4 -> borrarRegistro();
            case 5 -> modificarRegistro();
            case 6 -> mostrarRegistros();
            case 7 -> {
                return false;
            }
        }
        return true;
    }

    /**
     * Solicita la carga inicial de registros desde el fichero CSV hacia la base de datos.
     *
     * @throws BbddException Si falla la lectura del CSV o la escritura de la base de datos.
     */
    private static void cargarDesdeCsv() throws BbddException {
        int insertados = GestorBBDD.cargarDesdeCsv(RUTA_CSV_POR_DEFECTO, RUTA_BBDD);
        System.out.println("Carga completada. Registros nuevos añadidos: " + insertados);
    }

    /**
     * Solicita por consola los datos de un nuevo coche y su posición de inserción.
     *
     * @throws BbddException          Si la posición es inválida o la matrícula ya existe.
     * @throws EntradaSalidaException Si algún dato introducido por consola no es válido.
     */
    private static void insertarCoche() throws BbddException, EntradaSalidaException {
        int posicion = ConsolaUtils.leerEntero("Introduce la posición donde insertar: ");
        String matricula = ConsolaUtils.leerTextoNoVacio("Introduce la matrícula (máx. 7 caracteres): ");
        String marca = ConsolaUtils.leerTextoNoVacio("Introduce la marca: ");
        String modelo = ConsolaUtils.leerTextoNoVacio("Introduce el modelo: ");

        GestorBBDD.insertarEnPosicion(RUTA_BBDD, posicion, matricula, marca, modelo);
        System.out.println("Coche insertado correctamente en la posición " + posicion + ".");
    }

    /**
     * Ordena todos los registros del fichero de datos por el campo matrícula.
     *
     * @throws BbddException Si la base de datos está vacía o falla el acceso al fichero.
     */
    private static void ordenarRegistros() throws BbddException {
        GestorBBDD.ordenarPorMatricula(RUTA_BBDD);
        System.out.println("Base de datos ordenada por matrícula correctamente.");
    }

    /**
     * Permite elegir entre borrar un registro por su posición o por su matrícula.
     *
     * @throws BbddException          Si el registro no existe o la posición está fuera de rango.
     * @throws EntradaSalidaException Si la opción o el dato introducido son inválidos.
     */
    private static void borrarRegistro() throws BbddException, EntradaSalidaException {
        System.out.println("1. Borrar por posición");
        System.out.println("2. Borrar por matrícula");
        int modo = ConsolaUtils.leerEnteroEnRango("Elige el método de borrado (1-2): ", 1, 2);

        if (modo == 1) {
            int posicion = ConsolaUtils.leerEntero("Introduce la posición del registro a borrar: ");
            GestorBBDD.borrarPorPosicion(RUTA_BBDD, posicion);
        } else {
            String matricula = ConsolaUtils.leerTextoNoVacio("Introduce la matrícula del registro a borrar: ");
            GestorBBDD.borrarPorMatricula(RUTA_BBDD, matricula);
        }
        System.out.println("Registro borrado correctamente.");
    }

    /**
     * Solicita la posición y los nuevos valores de marca y modelo para modificar un registro,
     * manteniendo su matrícula original sin cambios.
     *
     * @throws BbddException          Si la posición es inválida o falla la actualización del fichero.
     * @throws EntradaSalidaException Si algún dato introducido por consola no es válido.
     */
    private static void modificarRegistro() throws BbddException, EntradaSalidaException {
        int posicion = ConsolaUtils.leerEntero("Introduce la posición del registro a modificar: ");
        String nuevaMarca = ConsolaUtils.leerTextoNoVacio("Introduce la nueva marca: ");
        String nuevoModelo = ConsolaUtils.leerTextoNoVacio("Introduce el nuevo modelo: ");

        GestorBBDD.modificarRegistro(RUTA_BBDD, posicion, nuevaMarca, nuevoModelo);
        System.out.println("Registro modificado correctamente (matrícula conservada).");
    }

    /**
     * Lista por pantalla todos los registros almacenados actualmente en la base de datos.
     *
     * @throws BbddException Si ocurre un error al leer el fichero de base de datos.
     */
    private static void mostrarRegistros() throws BbddException {
        List<String[]> registros = GestorBBDD.obtenerTodosLosRegistros(RUTA_BBDD);
        if (registros.isEmpty()) {
            System.out.println("La base de datos está vacía.");
            return;
        }

        System.out.println("\n--- Listado de registros (" + registros.size() + ") ---");
        for (int i = 0; i < registros.size(); i++) {
            String[] coche = registros.get(i);
            System.out.printf("Posición %d | Matrícula: %-7s | Marca: %-15s | Modelo: %s%n",
                    i, coche[0], coche[1], coche[2]);
        }
    }
}
