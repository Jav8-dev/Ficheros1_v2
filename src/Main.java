import exceptions.BbddException;
import exceptions.EntradaSalidaException;
import service.GestorBBDD;
import utils.MiEntradaSalida;

import java.util.List;

/**
 * Clase principal encargada de mostrar la interfaz de texto por consola
 * y ejecutar las acciones sobre la base de datos de coches.
 */
public class Main {

    /**
     * Metodo principal del programa. Mantiene el menu activo en un bucle
     * y captura todas las excepciones para que el programa nunca se detenga por un error.
     *
     * @param args Argumentos de linea de comandos (no se utilizan).
     */
    public static void main(String[] args) {
        // Rutas de los ficheros de trabajo en la carpeta del proyecto
        String rutaBbdd = "bbdd.dat";
        String rutaCsv = "BBDD_Coches.csv";
        // Variable booleana para controlar cuando quiere salir el usuario
        boolean seguir = true;

        while (seguir) {
            try {
                // Mostramos las opciones por pantalla
                mostrarMenu();
                // Pedimos una opcion valida entre 1 y 7
                int opcion = MiEntradaSalida.leerEnteroRango("Elige una opcion (1-7): ", 1, 7);

                // Segun la opcion elegida, ejecutamos una accion u otra
                switch (opcion) {
                    case 1:
                        // Opcion 1: Cargar los coches del CSV en el fichero .dat
                        GestorBBDD.cargarDesdeCsv(rutaCsv, rutaBbdd);
                        System.out.println("Datos del CSV cargados correctamente.");
                        break;

                    case 2:
                        // Opcion 2: Pedir posicion y datos del nuevo coche para insertarlo
                        int posInsertar = MiEntradaSalida.leerEntero("Introduce la posicion: ");
                        String matricula = MiEntradaSalida.leerTexto("Introduce la matricula (max 7 caracteres): ");
                        String marca = MiEntradaSalida.leerTexto("Introduce la marca: ");
                        String modelo = MiEntradaSalida.leerTexto("Introduce el modelo: ");

                        GestorBBDD.insertarEnPosicion(rutaBbdd, posInsertar, matricula, marca, modelo);
                        System.out.println("Coche insertado correctamente.");
                        break;

                    case 3:
                        // Opcion 3: Ordenar todos los registros del .dat por matricula
                        GestorBBDD.ordenarPorMatricula(rutaBbdd);
                        System.out.println("Fichero ordenado por matricula correctamente.");
                        break;

                    case 4:
                        // Opcion 4: Preguntar si quiere borrar por posicion o por matricula
                        System.out.println("1. Borrar por posicion");
                        System.out.println("2. Borrar por matricula");
                        int tipoBorrado = MiEntradaSalida.leerEnteroRango("Elige una opcion (1-2): ", 1, 2);

                        if (tipoBorrado == 1) {
                            int posBorrar = MiEntradaSalida.leerEntero("Introduce la posicion a borrar: ");
                            GestorBBDD.borrarPorPosicion(rutaBbdd, posBorrar);
                        } else {
                            String matBorrar = MiEntradaSalida.leerTexto("Introduce la matricula a borrar: ");
                            GestorBBDD.borrarPorMatricula(rutaBbdd, matBorrar);
                        }
                        System.out.println("Coche borrado correctamente.");
                        break;

                    case 5:
                        // Opcion 5: Modificar marca y modelo de una posicion sin cambiar la matricula
                        int posModificar = MiEntradaSalida.leerEntero("Introduce la posicion a modificar: ");
                        String nuevaMarca = MiEntradaSalida.leerTexto("Introduce la nueva marca: ");
                        String nuevoModelo = MiEntradaSalida.leerTexto("Introduce el nuevo modelo: ");

                        GestorBBDD.modificarRegistro(rutaBbdd, posModificar, nuevaMarca, nuevoModelo);
                        System.out.println("Coche modificado correctamente.");
                        break;

                    case 6:
                        // Opcion 6: Listar todos los registros guardados actualmente en el .dat
                        List<String[]> coches = GestorBBDD.obtenerTodosLosRegistros(rutaBbdd);
                        if (coches.isEmpty()) {
                            System.out.println("No hay coches guardados en la base de datos.");
                        } else {
                            for (int i = 0; i < coches.size(); i++) {
                                String[] c = coches.get(i);
                                System.out.println("Posicion: " + i + " | Matricula: " + c[0]
                                        + " | Marca: " + c[1] + " | Modelo: " + c[2]);
                            }
                        }
                        break;

                    case 7:
                        // Opcion 7: Cambiamos la bandera a false para salir del while
                        seguir = false;
                        System.out.println("Saliendo del programa...");
                        break;
                }
            } catch (BbddException e) {
                // Controlamos errores de la base de datos o ficheros
                System.out.println("Error: " + e.getMessage());
            } catch (EntradaSalidaException e) {
                // Controlamos errores de datos mal introducidos por teclado
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                // Capturamos cualquier otro imprevisto para cumplir con el control total de excepciones
                System.out.println("Ha ocurrido un error inesperado: " + e.getMessage());
            }
        }
    }

    /**
     * Muestra por consola el menu principal con todas las acciones disponibles.
     */
    public static void mostrarMenu() {
        System.out.println("\n=== MENU DE GESTION DE COCHES ===");
        System.out.println("1. Cargar informacion desde fichero CSV");
        System.out.println("2. Insertar un coche en una posicion concreta");
        System.out.println("3. Ordenar el fichero por matricula");
        System.out.println("4. Borrar un registro (por posicion o por matricula)");
        System.out.println("5. Modificar el registro de una posicion dada");
        System.out.println("6. Mostrar todos los registros");
        System.out.println("7. Salir");
    }
}
