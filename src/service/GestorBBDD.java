package service;

import exceptions.BbddException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Clase que se encarga de leer, escribir y modificar los registros de coches
 * en el fichero binario de la base de datos (71 bytes por registro).
 */
public class GestorBBDD {

    // Tamanios fijos de cada campo segun el esquema del ejercicio
    private static final int TAM_MATRICULA = 7;
    private static final int TAM_MARCA = 32;
    private static final int TAM_MODELO = 32;
    private static final int TAM_REGISTRO = TAM_MATRICULA + TAM_MARCA + TAM_MODELO;

    /**
     * Copia un texto dentro del array de bytes del registro en la posicion indicada.
     *
     * @param registro Array de 71 bytes donde se guarda el coche.
     * @param texto    Texto que queremos meter en el campo.
     * @param inicio   Posicion donde empieza el campo dentro del array.
     * @param maxBytes Cuantos bytes caben como maximo en ese campo.
     */
    private static void copiarCampo(byte[] registro, String texto, int inicio, int maxBytes) {
        if (texto != null) {
            // Pasamos el texto a bytes con ISO_8859_1 para que cada letra ocupe 1 byte
            byte[] bytesTexto = texto.getBytes(StandardCharsets.ISO_8859_1);
            int cantidad = Math.min(bytesTexto.length, maxBytes);
            System.arraycopy(bytesTexto, 0, registro, inicio, cantidad);
        }
    }

    /**
     * Convierte los datos de un coche (matricula, marca y modelo) en un array fijo de 71 bytes.
     *
     * @param matricula Matricula del coche.
     * @param marca     Marca del coche.
     * @param modelo    Modelo del coche.
     * @return Array de 71 bytes con los espacios rellenos al final de cada campo.
     */
    private static byte[] empaquetarRegistro(String matricula, String marca, String modelo) {
        byte[] registro = new byte[TAM_REGISTRO];
        // Rellenamos todo con espacios en blanco
        Arrays.fill(registro, (byte) ' ');

        copiarCampo(registro, matricula, 0, TAM_MATRICULA);
        copiarCampo(registro, marca, TAM_MATRICULA, TAM_MARCA);
        copiarCampo(registro, modelo, TAM_MATRICULA + TAM_MARCA, TAM_MODELO);

        return registro;
    }

    /**
     * Saca los 3 datos de un coche a partir de un array de 71 bytes.
     *
     * @param registro Array de 71 bytes leido del fichero.
     * @return Array de String con 3 posiciones: [0] matricula, [1] marca, [2] modelo.
     */
    private static String[] desempaquetarRegistro(byte[] registro) {
        String[] datos = new String[3];

        // Leemos cada trozo del array y quitamos los espacios sobrantes con trim()
        datos[0] = new String(registro, 0, TAM_MATRICULA, StandardCharsets.ISO_8859_1).trim();
        datos[1] = new String(registro, TAM_MATRICULA, TAM_MARCA, StandardCharsets.ISO_8859_1).trim();
        datos[2] = new String(registro, TAM_MATRICULA + TAM_MARCA, TAM_MODELO, StandardCharsets.ISO_8859_1).trim();

        return datos;
    }

    /**
     * Lee todos los registros del fichero binario y los devuelve en una lista.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @return Lista con todos los registros en arrays de 71 bytes.
     * @throws BbddException Si ocurre algun fallo al leer el fichero.
     */
    private static List<byte[]> leerFichero(String rutaBbdd) throws BbddException {
        List<byte[]> lista = new ArrayList<>();
        File fichero = new File(rutaBbdd);

        // Si todavia no existe el fichero, devolvemos la lista vacia
        if (!fichero.exists()) {
            return lista;
        }

        try (FileInputStream fis = new FileInputStream(fichero)) {
            byte[] buffer = new byte[TAM_REGISTRO];
            int leidos = fis.read(buffer);

            while (leidos == TAM_REGISTRO) {
                lista.add(buffer);
                // Creamos un array nuevo para la siguiente vuelta
                buffer = new byte[TAM_REGISTRO];
                leidos = fis.read(buffer);
            }
        } catch (IOException e) {
            throw new BbddException("Error al leer el fichero de la base de datos.");
        }

        return lista;
    }

    /**
     * Guarda toda la lista de registros en el fichero binario, sobrescribiendo lo que habia.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @param lista    Lista de registros de 71 bytes a guardar.
     * @throws BbddException Si ocurre algun fallo al escribir el fichero.
     */
    private static void guardarFichero(String rutaBbdd, List<byte[]> lista) throws BbddException {
        try (FileOutputStream fos = new FileOutputStream(rutaBbdd)) {
            for (int i = 0; i < lista.size(); i++) {
                fos.write(lista.get(i));
            }
        } catch (IOException e) {
            throw new BbddException("Error al guardar en el fichero de la base de datos.");
        }
    }

    /**
     * Busca la posicion de un coche en la lista usando su matricula.
     *
     * @param lista     Lista de registros cargados.
     * @param matricula Matricula a buscar.
     * @return La posicion del coche si existe, o -1 si no se encuentra.
     */
    private static int buscarPorMatricula(List<byte[]> lista, String matricula) {
        for (int i = 0; i < lista.size(); i++) {
            String[] datos = desempaquetarRegistro(lista.get(i));
            if (datos[0].equalsIgnoreCase(matricula.trim())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Carga los coches desde un fichero CSV y los guarda en la base de datos sin repetir matriculas.
     *
     * @param rutaCsv  Ruta del fichero CSV.
     * @param rutaBbdd Ruta del fichero .dat.
     * @throws BbddException Si el CSV no existe o hay un error al leerlo o guardarlo.
     */
    public static void cargarDesdeCsv(String rutaCsv, String rutaBbdd) throws BbddException {
        File ficheroCsv = new File(rutaCsv);
        if (!ficheroCsv.exists()) {
            throw new BbddException("No se ha encontrado el fichero CSV: " + rutaCsv);
        }

        List<byte[]> lista = leerFichero(rutaBbdd);

        try (BufferedReader br = new BufferedReader(new FileReader(ficheroCsv))) {
            // Leemos la primera linea (cabecera) para saltarla
            br.readLine();

            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    String[] partes = linea.split(",");
                    if (partes.length == 3) {
                        String matricula = partes[0].trim().toUpperCase();
                        String marca = partes[1].trim();
                        String modelo = partes[2].trim();

                        // Solo lo metemos si la matricula no estaba ya guardada
                        if (buscarPorMatricula(lista, matricula) == -1) {
                            byte[] registro = empaquetarRegistro(matricula, marca, modelo);
                            lista.add(registro);
                        }
                    }
                }
            }

            guardarFichero(rutaBbdd, lista);
        } catch (IOException e) {
            throw new BbddException("Error al leer el fichero CSV.");
        }
    }

    /**
     * Inserta un coche en una posicion concreta y desplaza los siguientes una posicion.
     *
     * @param rutaBbdd  Ruta del fichero .dat.
     * @param posicion  Posicion donde insertar.
     * @param matricula Matricula del coche.
     * @param marca     Marca del coche.
     * @param modelo    Modelo del coche.
     * @throws BbddException Si la posicion no es valida, la matricula esta vacia/repetida o supera 7 letras.
     */
    public static void insertarEnPosicion(String rutaBbdd, int posicion, String matricula, String marca, String modelo)
            throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);

        if (posicion < 0 || posicion > lista.size()) {
            throw new BbddException("Posicion no valida. Tiene que estar entre 0 y " + lista.size() + ".");
        }

        String matLimpia = matricula.trim().toUpperCase();
        if (matLimpia.isEmpty() || matLimpia.length() > TAM_MATRICULA) {
            throw new BbddException("La matricula no puede estar vacia ni tener mas de 7 caracteres.");
        }

        if (buscarPorMatricula(lista, matLimpia) != -1) {
            throw new BbddException("Ya existe un coche con la matricula " + matLimpia + ".");
        }

        byte[] nuevo = empaquetarRegistro(matLimpia, marca.trim(), modelo.trim());
        // Al hacer add(posicion, nuevo) se desplazan los demas automaticamente
        lista.add(posicion, nuevo);

        guardarFichero(rutaBbdd, lista);
    }

    /**
     * Ordena todos los registros del fichero de menor a mayor por su matricula.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @throws BbddException Si la base de datos esta vacia o falla el fichero.
     */
    public static void ordenarPorMatricula(String rutaBbdd) throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);

        if (lista.isEmpty()) {
            throw new BbddException("No hay coches para ordenar.");
        }

        // Ordenacion sencilla comparando de dos en dos (metodo de la burbuja)
        for (int i = 0; i < lista.size() - 1; i++) {
            for (int j = i + 1; j < lista.size(); j++) {
                String mat1 = desempaquetarRegistro(lista.get(i))[0];
                String mat2 = desempaquetarRegistro(lista.get(j))[0];

                if (mat1.compareToIgnoreCase(mat2) > 0) {
                    byte[] aux = lista.get(i);
                    lista.set(i, lista.get(j));
                    lista.set(j, aux);
                }
            }
        }

        guardarFichero(rutaBbdd, lista);
    }

    /**
     * Borra el coche que esta en la posicion indicada.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @param posicion Posicion del coche a borrar.
     * @throws BbddException Si la posicion esta fuera de rango.
     */
    public static void borrarPorPosicion(String rutaBbdd, int posicion) throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);

        if (posicion < 0 || posicion >= lista.size()) {
            throw new BbddException("Posicion no valida.");
        }

        lista.remove(posicion);
        guardarFichero(rutaBbdd, lista);
    }

    /**
     * Busca un coche por su matricula y lo borra del fichero.
     *
     * @param rutaBbdd  Ruta del fichero .dat.
     * @param matricula Matricula del coche a borrar.
     * @throws BbddException Si no existe ningun coche con esa matricula.
     */
    public static void borrarPorMatricula(String rutaBbdd, String matricula) throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);
        int pos = buscarPorMatricula(lista, matricula);

        if (pos == -1) {
            throw new BbddException("No se ha encontrado ningun coche con esa matricula.");
        }

        // Reutilizamos el metodo de borrar por posicion para no repetir codigo
        borrarPorPosicion(rutaBbdd, pos);
    }

    /**
     * Modifica la marca y el modelo de un coche en una posicion, sin tocar su matricula.
     *
     * @param rutaBbdd    Ruta del fichero .dat.
     * @param posicion    Posicion del coche a modificar.
     * @param nuevaMarca  Nueva marca.
     * @param nuevoModelo Nuevo modelo.
     * @throws BbddException Si la posicion no es valida.
     */
    public static void modificarRegistro(String rutaBbdd, int posicion, String nuevaMarca, String nuevoModelo)
            throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);

        if (posicion < 0 || posicion >= lista.size()) {
            throw new BbddException("Posicion no valida.");
        }

        // Sacamos la matricula original para mantenerla igual
        String[] cocheActual = desempaquetarRegistro(lista.get(posicion));
        byte[] cocheModificado = empaquetarRegistro(cocheActual[0], nuevaMarca.trim(), nuevoModelo.trim());

        lista.set(posicion, cocheModificado);
        guardarFichero(rutaBbdd, lista);
    }

    /**
     * Devuelve todos los coches de la base de datos listos para mostrarlos por pantalla.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @return Lista de arrays de String con [matricula, marca, modelo].
     * @throws BbddException Si ocurre un error al leer el fichero.
     */
    public static List<String[]> obtenerTodosLosRegistros(String rutaBbdd) throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);
        List<String[]> coches = new ArrayList<>();

        for (int i = 0; i < lista.size(); i++) {
            coches.add(desempaquetarRegistro(lista.get(i)));
        }

        return coches;
    }
}
