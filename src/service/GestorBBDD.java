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
import java.util.Collections;
import java.util.List;

/**
 * Clase encargada de gestionar el fichero binario de la base de datos de coches.
 * Cada coche se guarda como un registro de longitud fija de 71 bytes (7 + 32 + 32),
 * sin necesidad de crear una clase Coche.
 */
public class GestorBBDD {

    // Constantes con el tamanio fijo en bytes de cada campo del registro
    private static final int TAM_MATRICULA = 7;
    private static final int TAM_MARCA = 32;
    private static final int TAM_MODELO = 32;
    // Tamanio total de un coche en el fichero .dat (71 bytes)
    private static final int TAM_REGISTRO = TAM_MATRICULA + TAM_MARCA + TAM_MODELO;

    /**
     * Copia un texto dentro del array de bytes del registro en la posicion indicada
     * y respetando el limite maximo de bytes del campo.
     *
     * @param registro Array de 71 bytes donde se va a guardar el campo.
     * @param texto    Texto que queremos escribir (matricula, marca o modelo).
     * @param inicio   Byte exacto dentro del array de 71 bytes donde empieza el campo.
     * @param maxBytes Numero maximo de bytes que puede ocupar ese campo.
     */
    private static void copiarCampo(byte[] registro, String texto, int inicio, int maxBytes) {
        // Comprobamos que el texto no sea null para evitar errores al sacar sus bytes
        if (texto != null) {
            // Convertimos el String a bytes usando ISO_8859_1 para que cada caracter ocupe exactamente 1 byte
            byte[] bytesTexto = texto.getBytes(StandardCharsets.ISO_8859_1);
            // Si el texto es mas largo que el hueco disponible, solo copiamos hasta el maximo permitido
            int cantidad = Math.min(bytesTexto.length, maxBytes);
            /*
             * System.arraycopy copia bytes de un array a otro:
             * - bytesTexto: array de origen (el texto convertido a bytes)
             * - 0: empezamos a leer desde el primer byte del texto
             * - registro: array destino (el bloque de 71 bytes del coche)
             * - inicio: posicion dentro de 'registro' donde empezamos a pegar
             * - cantidad: numero exacto de bytes que vamos a copiar
             */
            System.arraycopy(bytesTexto, 0, registro, inicio, cantidad);
        }
    }

    /**
     * Empaqueta los 3 datos de un coche (matricula, marca y modelo) en un unico
     * array fijo de 71 bytes, rellenando con espacios los huecos libres.
     *
     * @param matricula Matricula del coche (hasta 7 bytes).
     * @param marca     Marca del coche (hasta 32 bytes).
     * @param modelo    Modelo del coche (hasta 32 bytes).
     * @return Array de 71 bytes listo para escribirse en el fichero .dat.
     */
    private static byte[] empaquetarRegistro(String matricula, String marca, String modelo) {
        // Creamos el bloque vacio de 71 bytes
        byte[] registro = new byte[TAM_REGISTRO];
        // Rellenamos todas las posiciones con espacios en blanco para mantener el ancho fijo
        Arrays.fill(registro, (byte) ' ');

        // Copiamos cada campo en su hueco correspondiente:
        // Matricula: empieza en el byte 0 (ocupa 7)
        copiarCampo(registro, matricula, 0, TAM_MATRICULA);
        // Marca: empieza en el byte 7 (ocupa 32)
        copiarCampo(registro, marca, TAM_MATRICULA, TAM_MARCA);
        // Modelo: empieza en el byte 39 (ocupa 32)
        copiarCampo(registro, modelo, TAM_MATRICULA + TAM_MARCA, TAM_MODELO);

        return registro;
    }

    /**
     * Desempaqueta un registro de 71 bytes leido del fichero y lo convierte en un
     * array clasico de 3 String: [0] matricula, [1] marca y [2] modelo.
     *
     * @param registro Array de 71 bytes que representa un coche.
     * @return Array de String con los 3 campos limpios (sin espacios de relleno).
     */
    private static String[] desempaquetarRegistro(byte[] registro) {
        String[] datos = new String[3];

        /*
         * El constructor new String(array, offset, longitud, charset) extrae un trozo del array de bytes:
         * - registro: el array de 71 bytes completo
         * - offset: byte donde empieza ese campo
         * - longitud: cuantos bytes ocupa ese campo
         * - StandardCharsets.ISO_8859_1: misma codificacion usada al guardar (1 caracter = 1 byte)
         * Por ultimo usamos .trim() para quitar los espacios que pusimos de relleno.
         */
        datos[0] = new String(registro, 0, TAM_MATRICULA, StandardCharsets.ISO_8859_1).trim();
        datos[1] = new String(registro, TAM_MATRICULA, TAM_MARCA, StandardCharsets.ISO_8859_1).trim();
        datos[2] = new String(registro, TAM_MATRICULA + TAM_MARCA, TAM_MODELO, StandardCharsets.ISO_8859_1).trim();

        return datos;
    }

    /**
     * Lee el fichero binario .dat de principio a fin y carga todos los registros
     * en una lista de arrays de 71 bytes.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @return Lista con todos los coches encontrados (o lista vacia si el fichero aun no existe).
     * @throws BbddException Si ocurre un error de entrada/salida al leer el fichero.
     */
    private static List<byte[]> leerFichero(String rutaBbdd) throws BbddException {
        List<byte[]> lista = new ArrayList<>();
        File fichero = new File(rutaBbdd);

        // Si el fichero .dat todavia no se ha creado, devolvemos la lista vacia sin dar error
        if (!fichero.exists()) {
            return lista;
        }

        // Usamos FileInputStream dentro de try-with-resources para que el flujo se cierre solo al terminar
        try (FileInputStream fis = new FileInputStream(fichero)) {
            // Buffer temporal para ir leyendo registros de 71 en 71 bytes
            byte[] buffer = new byte[TAM_REGISTRO];
            // fis.read(buffer) devuelve cuantos bytes ha podido leer (-1 si llego al final)
            int leidos = fis.read(buffer);

            // Mientras consigamos leer un registro completo de 71 bytes seguimos guardando
            while (leidos == TAM_REGISTRO) {
                lista.add(buffer);
                // Creamos un array nuevo en cada vuelta; si no, todas las posiciones de la lista apuntarian al mismo
                buffer = new byte[TAM_REGISTRO];
                leidos = fis.read(buffer);
            }
        } catch (IOException e) {
            throw new BbddException("Error al leer el fichero de la base de datos.");
        }

        return lista;
    }

    /**
     * Escribe toda la lista de registros en el fichero binario .dat,
     * sobrescribiendo el contenido anterior.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @param lista    Lista de registros de 71 bytes que queremos guardar.
     * @throws BbddException Si ocurre un error al escribir en el fichero.
     */
    private static void guardarFichero(String rutaBbdd, List<byte[]> lista) throws BbddException {
        // FileOutputStream abre el fichero para escribir bytes (si no existe, lo crea; si existe, lo sobrescribe)
        try (FileOutputStream fos = new FileOutputStream(rutaBbdd)) {
            // Recorremos la lista y vamos escribiendo cada bloque de 71 bytes seguido en el fichero
            for (int i = 0; i < lista.size(); i++) {
                fos.write(lista.get(i));
            }
        } catch (IOException e) {
            throw new BbddException("Error al guardar en el fichero de la base de datos.");
        }
    }

    /**
     * Busca la posicion de un coche dentro de la lista comparando su matricula (campo clave).
     *
     * @param lista     Lista de registros cargados en memoria.
     * @param matricula Matricula que queremos localizar.
     * @return El indice (posicion) del coche si existe, o -1 si no se encuentra.
     */
    private static int buscarPorMatricula(List<byte[]> lista, String matricula) {
        // Recorremos todos los registros uno a uno
        for (int i = 0; i < lista.size(); i++) {
            // Desempaquetamos el registro actual para poder leer su matricula en String
            String[] datos = desempaquetarRegistro(lista.get(i));
            // Comparamos ignorando mayusculas/minusculas y quitando espacios
            if (datos[0].equalsIgnoreCase(matricula.trim())) {
                return i;
            }
        }
        // Si termina el bucle sin encontrarla, devolvemos -1
        return -1;
    }

    /**
     * Carga la informacion desde un fichero CSV y la guarda en el fichero .dat,
     * evitando insertar coches cuya matricula ya exista en la base de datos.
     *
     * @param rutaCsv  Ruta del fichero CSV de origen.
     * @param rutaBbdd Ruta del fichero .dat de destino.
     * @throws BbddException Si el CSV no existe o falla la lectura/escritura de ficheros.
     */
    public static void cargarDesdeCsv(String rutaCsv, String rutaBbdd) throws BbddException {
        File ficheroCsv = new File(rutaCsv);
        // Comprobamos antes de abrirlo que el CSV exista realmente
        if (!ficheroCsv.exists()) {
            throw new BbddException("No se ha encontrado el fichero CSV: " + rutaCsv);
        }

        // Cargamos los coches que ya hubiera guardados en el .dat para no perderlos ni duplicar matriculas
        List<byte[]> lista = leerFichero(rutaBbdd);

        // Usamos BufferedReader con FileReader para leer el CSV linea a linea
        try (BufferedReader br = new BufferedReader(new FileReader(ficheroCsv))) {
            // Leemos la primera linea (cabecera: Matricula,Marca,Modelo) para saltarla
            br.readLine();

            String linea;
            // Leemos cada linea del CSV hasta que readLine() devuelva null (fin del archivo)
            while ((linea = br.readLine()) != null) {
                // Ignoramos posibles lineas en blanco al final del CSV
                if (!linea.trim().isEmpty()) {
                    // Separamos los 3 campos usando la coma como separador
                    String[] partes = linea.split(",");
                    if (partes.length == 3) {
                        // Limpiamos espacios y pasamos la matricula a mayusculas para unificar formato
                        String matricula = partes[0].trim().toUpperCase();
                        String marca = partes[1].trim();
                        String modelo = partes[2].trim();

                        // Si buscarPorMatricula devuelve -1 significa que esa matricula no esta repetida
                        if (buscarPorMatricula(lista, matricula) == -1) {
                            // Empaquetamos los 3 datos en 71 bytes y lo aniadimos a la lista
                            byte[] registro = empaquetarRegistro(matricula, marca, modelo);
                            lista.add(registro);
                        }
                    }
                }
            }

            // Guardamos la lista actualizada en el fichero .dat
            guardarFichero(rutaBbdd, lista);
        } catch (IOException e) {
            throw new BbddException("Error al leer el fichero CSV.");
        }
    }

    /**
     * Inserta un coche en una posicion concreta del fichero, desplazando hacia adelante
     * el registro que estaba en esa posicion y todos los posteriores.
     *
     * @param rutaBbdd  Ruta del fichero .dat.
     * @param posicion  Posicion donde insertar (entre 0 y el total actual de coches).
     * @param matricula Matricula del nuevo coche (unica, maximo 7 caracteres).
     * @param marca     Marca del nuevo coche.
     * @param modelo    Modelo del nuevo coche.
     * @throws BbddException Si la posicion es invalida, la matricula es incorrecta o ya existe.
     */
    public static void insertarEnPosicion(String rutaBbdd, int posicion, String matricula, String marca, String modelo)
            throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);

        // Permitimos insertar desde 0 hasta lista.size() (al final)
        if (posicion < 0 || posicion > lista.size()) {
            throw new BbddException("Posicion no valida. Tiene que estar entre 0 y " + lista.size() + ".");
        }

        // Normalizamos la matricula quitando espacios y poniendola en mayusculas
        String matLimpia = matricula.trim().toUpperCase();
        if (matLimpia.isEmpty() || matLimpia.length() > TAM_MATRICULA) {
            throw new BbddException("La matricula no puede estar vacia ni tener mas de 7 caracteres.");
        }

        // Comprobamos que no haya otro coche con la misma matricula (clave unica)
        if (buscarPorMatricula(lista, matLimpia) != -1) {
            throw new BbddException("Ya existe un coche con la matricula " + matLimpia + ".");
        }

        // Creamos el bloque de 71 bytes con los datos del nuevo coche
        byte[] nuevo = empaquetarRegistro(matLimpia, marca.trim(), modelo.trim());
        // El metodo add(posicion, elemento) de List inserta en ese hueco y desplaza el resto una posicion
        lista.add(posicion, nuevo);

        // Volcamos los cambios al fichero .dat
        guardarFichero(rutaBbdd, lista);
    }

    /**
     * Ordena todos los registros del fichero alfabeticamente por el campo matricula.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @throws BbddException Si no hay registros que ordenar o falla el acceso al fichero.
     */
    public static void ordenarPorMatricula(String rutaBbdd) throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);

        if (lista.isEmpty()) {
            throw new BbddException("No hay coches para ordenar.");
        }

        // 1. Sacamos solo las matriculas a una lista de Strings
        List<String> matriculas = new ArrayList<>();
        for (int i = 0; i < lista.size(); i++) {
            String matricula = desempaquetarRegistro(lista.get(i))[0];
            matriculas.add(matricula);
        }

        // 2. Ordenamos las matriculas alfabeticamente (sin distinguir mayusculas)
        Collections.sort(matriculas, String.CASE_INSENSITIVE_ORDER);

        // 3. Reconstruimos la lista de registros siguiendo el orden de las matriculas
        List<byte[]> listaOrdenada = new ArrayList<>();
        for (int i = 0; i < matriculas.size(); i++) {
            int pos = buscarPorMatricula(lista, matriculas.get(i));
            listaOrdenada.add(lista.get(pos));
        }

        // Guardamos la lista ya ordenada en el fichero .dat
        guardarFichero(rutaBbdd, listaOrdenada);
    }

    /**
     * Borra el registro que ocupa la posicion indicada.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @param posicion Indice del coche a borrar.
     * @throws BbddException Si la posicion esta fuera de rango o falla el fichero.
     */
    public static void borrarPorPosicion(String rutaBbdd, int posicion) throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);

        // Comprobamos que la posicion exista dentro de la lista
        if (posicion < 0 || posicion >= lista.size()) {
            throw new BbddException("Posicion no valida.");
        }

        // Eliminamos el registro de la lista y guardamos el fichero actualizado
        lista.remove(posicion);
        guardarFichero(rutaBbdd, lista);
    }

    /**
     * Busca un coche por su matricula y lo elimina del fichero.
     *
     * @param rutaBbdd  Ruta del fichero .dat.
     * @param matricula Matricula del coche que queremos borrar.
     * @throws BbddException Si no se encuentra ningun coche con esa matricula.
     */
    public static void borrarPorMatricula(String rutaBbdd, String matricula) throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);
        // Buscamos en que posicion esta esa matricula
        int pos = buscarPorMatricula(lista, matricula);

        if (pos == -1) {
            throw new BbddException("No se ha encontrado ningun coche con esa matricula.");
        }

        // Reutilizamos el metodo borrarPorPosicion para no repetir el codigo de borrado y guardado
        borrarPorPosicion(rutaBbdd, pos);
    }

    /**
     * Modifica la marca y el modelo de un coche situado en una posicion dada,
     * manteniendo siempre su matricula original sin cambios.
     *
     * @param rutaBbdd    Ruta del fichero .dat.
     * @param posicion    Posicion del coche a modificar.
     * @param nuevaMarca  Nueva marca del coche.
     * @param nuevoModelo Nuevo modelo del coche.
     * @throws BbddException Si la posicion no es valida o falla el fichero.
     */
    public static void modificarRegistro(String rutaBbdd, int posicion, String nuevaMarca, String nuevoModelo)
            throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);

        // Validamos que la posicion exista
        if (posicion < 0 || posicion >= lista.size()) {
            throw new BbddException("Posicion no valida.");
        }

        // Desempaquetamos el coche actual para recuperar su matricula original
        String[] cocheActual = desempaquetarRegistro(lista.get(posicion));
        // Creamos el nuevo registro de 71 bytes conservando cocheActual[0] (la matricula)
        byte[] cocheModificado = empaquetarRegistro(cocheActual[0], nuevaMarca.trim(), nuevoModelo.trim());

        // Sobrescribimos esa posicion en la lista y guardamos en el fichero .dat
        lista.set(posicion, cocheModificado);
        guardarFichero(rutaBbdd, lista);
    }

    /**
     * Devuelve todos los registros de la base de datos convertidos a arrays de String
     * para que la interfaz de texto pueda mostrarlos por pantalla.
     *
     * @param rutaBbdd Ruta del fichero .dat.
     * @return Lista de arrays [matricula, marca, modelo].
     * @throws BbddException Si ocurre un error al leer el fichero.
     */
    public static List<String[]> obtenerTodosLosRegistros(String rutaBbdd) throws BbddException {
        List<byte[]> lista = leerFichero(rutaBbdd);
        List<String[]> coches = new ArrayList<>();

        // Desempaquetamos cada registro de 71 bytes a String[3] y lo aniadimos a la lista
        for (int i = 0; i < lista.size(); i++) {
            coches.add(desempaquetarRegistro(lista.get(i)));
        }

        return coches;
    }
}
