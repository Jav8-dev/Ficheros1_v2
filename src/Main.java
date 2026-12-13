import exceptions.BbddException;
import exceptions.EntradaSalidaException;
import service.GestorBBDD;
import utils.MiEntradaSalida;

import java.util.List;

/**
 * Clase principal con el menu de texto para manejar la base de datos de coches.
 */
public class Main {

    /**
     * Metodo principal que ejecuta el menu en bucle hasta que el usuario decide salir.
     *
     * @param args Argumentos de entrada (no se usan).
     */
    public static void main(String[] args) {
        String rutaBbdd = "bbdd.dat";
        String rutaCsv = "BBDD_Coches.csv";
        boolean seguir = true;

        while (seguir) {
            try {
                mostrarMenu();
                int opcion = MiEntradaSalida.leerEnteroRango("Elige una opcion (1-7): ", 1, 7);

                switch (opcion) {
                    case 1:
                        // Cargar datos desde el CSV
                        GestorBBDD.cargarDesdeCsv(rutaCsv, rutaBbdd);
                        System.out.println("Datos del CSV cargados correctamente.");
                        break;

                    case 2:
                        // Insertar un coche en una posicion concreta
                        int posInsertar = MiEntradaSalida.leerEntero("Introduce la posicion: ");
                        String matricula = MiEntradaSalida.leerTexto("Introduce la matricula (max 7 caracteres): ");
                        String marca = MiEntradaSalida.leerTexto("Introduce la marca: ");
                        String modelo = MiEntradaSalida.leerTexto("Introduce el modelo: ");

                        GestorBBDD.insertarEnPosicion(rutaBbdd, posInsertar, matricula, marca, modelo);
                        System.out.println("Coche insertado correctamente.");
                        break;

                    case 3:
                        // Ordenar el fichero por matricula
                        GestorBBDD.ordenarPorMatricula(rutaBbdd);
                        System.out.println("Fichero ordenado por matricula correctamente.");
                        break;

                    case 4:
                        // Borrar por posicion o por matricula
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
                        // Modificar marca y modelo de una posicion dada
                        int posModificar = MiEntradaSalida.leerEntero("Introduce la posicion a modificar: ");
                        String nuevaMarca = MiEntradaSalida.leerTexto("Introduce la nueva marca: ");
                        String nuevoModelo = MiEntradaSalida.leerTexto("Introduce el nuevo modelo: ");

                        GestorBBDD.modificarRegistro(rutaBbdd, posModificar, nuevaMarca, nuevoModelo);
                        System.out.println("Coche modificado correctamente.");
                        break;

                    case 6:
                        // Mostrar todos los registros de la BBDD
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
                        // Salir del programa
                        seguir = false;
                        System.out.println("Saliendo del programa...");
                        break;
                }
            } catch (BbddException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (EntradaSalidaException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Ha ocurrido un error inesperado: " + e.getMessage());
            }
        }
    }

    /**
     * Imprime por consola las opciones del menu principal.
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
