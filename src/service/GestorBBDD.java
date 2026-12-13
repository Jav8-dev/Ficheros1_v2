package service;

import exceptions.BbddException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Servicio encargado de gestionar la base de datos de vehículos almacenada
 * en un fichero binario de registros de longitud fija (71 bytes por registro).
 * <p>
 * Estructura fija de cada registro:
 * - Matrícula: 7 bytes (campo clave único)
 * - Marca: 32 bytes
 * - Modelo: 32 bytes
 */
public class GestorBBDD {

    // Tamaño fijo en bytes de cada campo según la especificación del registro
    private static final int TAM_MATRICULA = 7;
    private static final int TAM_MARCA = 32;
    private static final int TAM_MODELO = 32;
    private static final int TAM_REGISTRO = TAM_MATRICULA + TAM_MARCA + TAM_MODELO;

    // Codificación de 1 byte por carácter para garantizar el tamaño fijo de los campos
    private static final Charset CODIFICACION = StandardCharsets.ISO_8859_1;

    /**
     * Valida que un campo de texto no sea nulo ni esté vacío tras eliminar espacios.
     *
     * @param valor       Valor de texto a validar.
     * @param nombreCampo Nombre descriptivo del campo para el mensaje de error.
     * @return El texto limpio (sin espacios iniciales ni finales).
     * @throws BbddException Si el valor es nulo o está vacío.
     */
    private static String validarTexto(String valor, String nombreCampo) throws BbddException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new BbddException("El campo '" + nombreCampo + "' no puede estar vacío.");
        }
        return valor.trim();
    }

    /**
     * Valida y normaliza una matrícula, asegurando que no esté vacía y no supere los 7 bytes.
     *
     * @param matricula Matrícula introducida.
     * @return Matrícula normalizada en mayúsculas y sin espacios extremos.
     * @throws BbddException Si la matrícula es vacía o supera la longitud máxima permitida.
     */
    private static String validarMatricula(String matricula) throws BbddException {
        String matriculaLimpia = validarTexto(matricula, "Matrícula").toUpperCase();
        if (matriculaLimpia.getBytes(CODIFICACION).length > TAM_MATRICULA) {
            throw new BbddException("La matrícula no puede superar los " + TAM_MATRICULA + " caracteres.");
        }
        return matriculaLimpia;
    }

    /**
     * Valida que una posición corresponda a un registro existente dentro de la lista.
     *
     * @param posicion Índice a comprobar.
     * @param total    Número total de registros disponibles.
     * @throws BbddException Si la posición está fuera del rango [0, total - 1].
     */
    private static void validarPosicionExistente(int posicion, int total) throws BbddException {
        if (total == 0) {
            throw new BbddException("La base de datos está vacía. No hay registros disponibles.");
        }
        if (posicion < 0 || posicion >= total) {
            throw new BbddException("Posición fuera de rango. Debe estar entre 0 y " + (total - 1) + ".");
        }
    }

    /**
     * Copia una cadena de texto dentro de un array de bytes destino en el desplazamiento
     * y con el límite máximo indicados.
     *
     * @param destino  Array de bytes que representa el registro completo.
     * @param texto    Texto a escribir en el campo.
     * @param inicio   Posición inicial (offset) dentro del registro.
     * @param maxBytes Longitud máxima en bytes del campo.
     */
    private static void escribirCampo(byte[] destino, String texto, int inicio, int maxBytes) {
        if (texto != null) {
            byte[] bytesTexto = texto.getBytes(CODIFICACION);
            int longitudACopiar = Math.min(bytesTexto.length, maxBytes);
            System.arraycopy(bytesTexto, 0, destino, inicio, longitudACopiar);
        }
    }

    /**
     * Extrae un campo de texto desde un registro de bytes y elimina los espacios de relleno.
     *
     * @param registro Array de 71 bytes del registro.
     * @param inicio   Posición inicial (offset) del campo.
     * @param maxBytes Longitud en bytes del campo.
     * @return Texto del campo sin espacios sobrantes.
     */
    private static String leerCampo(byte[] registro, int inicio, int maxBytes) {
        return new String(registro, inicio, maxBytes, CODIFICACION).trim();
    }

    /**
     * Empaqueta los tres datos de un vehículo en un array de bytes de longitud fija (71 bytes),
     * rellenando con espacios las posiciones no utilizadas.
     *
     * @param matricula Matrícula del vehículo (máx. 7 bytes).
     * @param marca     Marca del vehículo (máx. 32 bytes).
     * @param modelo    Modelo del vehículo (máx. 32 bytes).
     * @return Array de 71 bytes con el registro formateado.
     */
    private static byte[] empaquetarRegistro(String matricula, String marca, String modelo) {
        byte[] registro = new byte[TAM_REGISTRO];
        // Rellenamos todo el registro con espacios en blanco para mantener el formato fijo
        Arrays.fill(registro, (byte) ' ');

        escribirCampo(registro, matricula, 0, TAM_MATRICULA);
        escribirCampo(registro, marca, TAM_MATRICULA, TAM_MARCA);
        escribirCampo(registro, modelo, TAM_MATRICULA + TAM_MARCA, TAM_MODELO);

        return registro;
    }

    /**
     * Desempaqueta un registro de 71 bytes en un array de 3 cadenas:
     * índice 0 = matrícula, índice 1 = marca, índice 2 = modelo.
     *
     * @param registro Array de 71 bytes leído del fichero.
     * @return Array de String con los tres campos del vehículo.
     */
    private static String[] desempaquetarRegistro(byte[] registro) {
        return new String[]{
                leerCampo(registro, 0, TAM_MATRICULA),
                leerCampo(registro, TAM_MATRICULA, TAM_MARCA),
                leerCampo(registro, TAM_MATRICULA + TAM_MARCA, TAM_MODELO)
        };
    }

    /**
     * Lee todos los registros almacenados en el fichero de base de datos binario.
     * Si el fichero no existe aún, devuelve una lista vacía.
     *
     * @param rutaBbdd Ruta al fichero binario de datos (.dat).
     * @return Lista de registros (cada registro es un array de 71 bytes).
     * @throws BbddException Si ocurre un error de lectura o el fichero tiene un tamaño corrupto.
     */
    private static List<byte[]> cargarRegistros(String rutaBbdd) throws BbddException {
        List<byte[]> registros = new ArrayList<>();
        File fichero = new File(rutaBbdd);

        if (!fichero.exists()) {
            return registros;
        }

        // Leemos bloques exactos de TAM_REGISTRO bytes usando FileInputStream
        try (FileInputStream fis = new FileInputStream(fichero)) {
            byte[] buffer = new byte[TAM_REGISTRO];
            int bytesLeidos;

            while ((bytesLeidos = fis.read(buffer)) != -1) {
                if (bytesLeidos < TAM_REGISTRO) {
                    throw new BbddException(
                            "El fichero de base de datos contiene un registro incompleto (" + bytesLeidos + " bytes)."
                    );
                }
                registros.add(buffer);
                // Creamos un nuevo buffer en cada iteración para no sobrescribir los ya añadidos
                buffer = new byte[TAM_REGISTRO];
            }
        } catch (IOException e) {
            throw new BbddException("Error al leer el fichero de base de datos: " + e.getMessage(), e);
        }

        return registros;
    }

    /**
     * Escribe la lista completa de registros en el fichero binario de base de datos,
     * sobrescribiendo su contenido anterior.
     *
     * @param rutaBbdd  Ruta al fichero binario de datos (.dat).
     * @param registros Lista de registros de 71 bytes a guardar.
     * @throws BbddException Si ocurre un error al escribir en el fichero.
     */
    private static void guardarRegistros(String rutaBbdd, List<byte[]> registros) throws BbddException {
        try (FileOutputStream fos = new FileOutputStream(rutaBbdd)) {
            for (byte[] registro : registros) {
                fos.write(registro);
            }
        } catch (IOException e) {
            throw new BbddException("Error al guardar el fichero de base de datos: " + e.getMessage(), e);
        }
    }

    /**
     * Busca la posición de un registro en la lista comparando su matrícula (campo clave).
     *
     * @param registros Lista de registros cargados en memoria.
     * @param matricula Matrícula a buscar (no distingue mayúsculas/minúsculas).
     * @return Índice del registro si se encuentra, o -1 si no existe.
     */
    private static int buscarPosicionPorMatricula(List<byte[]> registros, String matricula) {
        String objetivo = matricula.trim();
        for (int i = 0; i < registros.size(); i++) {
            String matriculaActual = leerCampo(registros.get(i), 0, TAM_MATRICULA);
            if (matriculaActual.equalsIgnoreCase(objetivo)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Carga los registros desde un fichero CSV y los añade al fichero de base de datos,
     * evitando duplicados por el campo clave (matrícula).
     *
     * @param rutaCsv  Ruta del fichero CSV de origen.
     * @param rutaBbdd Ruta del fichero binario de base de datos (.dat).
     * @return Número de registros nuevos insertados desde el CSV.
     * @throws BbddException Si el CSV no existe, tiene un formato inválido o falla la E/S.
     */
    public static int cargarDesdeCsv(String rutaCsv, String rutaBbdd) throws BbddException {
        File ficheroCsv = new File(rutaCsv);
        if (!ficheroCsv.exists() || !ficheroCsv.isFile()) {
            throw new BbddException("No se encontró el fichero CSV en la ruta: " + rutaCsv);
        }

        List<byte[]> registros = cargarRegistros(rutaBbdd);
        int insertados = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(ficheroCsv, StandardCharsets.UTF_8))) {
            // Saltamos la primera línea correspondiente a la cabecera del CSV
            String cabecera = br.readLine();
            if (cabecera == null) {
                throw new BbddException("El fichero CSV está vacío.");
            }

            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(",");
                if (partes.length != 3) {
                    throw new BbddException("Línea con formato incorrecto en el CSV: " + linea);
                }

                String matricula = validarMatricula(partes[0]);
                String marca = validarTexto(partes[1], "Marca");
                String modelo = validarTexto(partes[2], "Modelo");

                // Solo insertamos si no existe ya un vehículo con esa matrícula
                if (buscarPosicionPorMatricula(registros, matricula) == -1) {
                    registros.add(empaquetarRegistro(matricula, marca, modelo));
                    insertados++;
                }
            }

            guardarRegistros(rutaBbdd, registros);
            return insertados;
        } catch (IOException e) {
            throw new BbddException("Error al leer el fichero CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Inserta un nuevo coche en una posición concreta del fichero, desplazando una posición
     * hacia adelante el registro que ocupaba ese lugar y todos los posteriores.
     *
     * @param rutaBbdd  Ruta del fichero binario de datos.
     * @param posicion  Posición de inserción (entre 0 y el total actual de registros).
     * @param matricula Matrícula del vehículo (única).
     * @param marca     Marca del vehículo.
     * @param modelo    Modelo del vehículo.
     * @throws BbddException Si la posición es inválida, algún campo es erróneo o la matrícula ya existe.
     */
    public static void insertarEnPosicion(String rutaBbdd, int posicion, String matricula, String marca, String modelo)
            throws BbddException {
        List<byte[]> registros = cargarRegistros(rutaBbdd);

        // Permitimos insertar hasta registros.size() para poder añadir también al final
        if (posicion < 0 || posicion > registros.size()) {
            throw new BbddException("Posición no válida. Debe estar entre 0 y " + registros.size() + ".");
        }

        String matriculaLimpia = validarMatricula(matricula);
        String marcaLimpia = validarTexto(marca, "Marca");
        String modeloLimpio = validarTexto(modelo, "Modelo");

        if (buscarPosicionPorMatricula(registros, matriculaLimpia) != -1) {
            throw new BbddException("Ya existe un coche registrado con la matrícula " + matriculaLimpia + ".");
        }

        // List.add(posicion, elemento) desplaza automáticamente los elementos posteriores
        registros.add(posicion, empaquetarRegistro(matriculaLimpia, marcaLimpia, modeloLimpio));
        guardarRegistros(rutaBbdd, registros);
    }

    /**
     * Ordena todos los registros del fichero de base de datos alfabéticamente por matrícula.
     *
     * @param rutaBbdd Ruta del fichero binario de datos.
     * @throws BbddException Si la base de datos está vacía o ocurre un error de E/S.
     */
    public static void ordenarPorMatricula(String rutaBbdd) throws BbddException {
        List<byte[]> registros = cargarRegistros(rutaBbdd);
        if (registros.isEmpty()) {
            throw new BbddException("No hay registros que ordenar en la base de datos.");
        }

        registros.sort((reg1, reg2) -> {
            String mat1 = leerCampo(reg1, 0, TAM_MATRICULA);
            String mat2 = leerCampo(reg2, 0, TAM_MATRICULA);
            return mat1.compareToIgnoreCase(mat2);
        });

        guardarRegistros(rutaBbdd, registros);
    }

    /**
     * Borra el registro situado en la posición indicada.
     *
     * @param rutaBbdd Ruta del fichero binario de datos.
     * @param posicion Posición del registro a eliminar.
     * @throws BbddException Si la posición no es válida o ocurre un error de E/S.
     */
    public static void borrarPorPosicion(String rutaBbdd, int posicion) throws BbddException {
        List<byte[]> registros = cargarRegistros(rutaBbdd);
        validarPosicionExistente(posicion, registros.size());

        registros.remove(posicion);
        guardarRegistros(rutaBbdd, registros);
    }

    /**
     * Busca un vehículo por su matrícula y elimina su registro del fichero.
     *
     * @param rutaBbdd  Ruta del fichero binario de datos.
     * @param matricula Matrícula del coche que se desea borrar.
     * @throws BbddException Si la matrícula no es válida, no existe o falla el acceso al fichero.
     */
    public static void borrarPorMatricula(String rutaBbdd, String matricula) throws BbddException {
        String matriculaLimpia = validarMatricula(matricula);
        List<byte[]> registros = cargarRegistros(rutaBbdd);

        int posicion = buscarPosicionPorMatricula(registros, matriculaLimpia);
        if (posicion == -1) {
            throw new BbddException("No existe ningún coche con la matrícula " + matriculaLimpia + ".");
        }

        registros.remove(posicion);
        guardarRegistros(rutaBbdd, registros);
    }

    /**
     * Modifica la marca y el modelo de un registro en una posición dada,
     * manteniendo intacto su campo matrícula.
     *
     * @param rutaBbdd    Ruta del fichero binario de datos.
     * @param posicion    Posición del registro a modificar.
     * @param nuevaMarca  Nueva marca del vehículo.
     * @param nuevoModelo Nuevo modelo del vehículo.
     * @throws BbddException Si la posición está fuera de rango o los campos nuevos están vacíos.
     */
    public static void modificarRegistro(String rutaBbdd, int posicion, String nuevaMarca, String nuevoModelo)
            throws BbddException {
        List<byte[]> registros = cargarRegistros(rutaBbdd);
        validarPosicionExistente(posicion, registros.size());

        String marcaLimpia = validarTexto(nuevaMarca, "Marca");
        String modeloLimpio = validarTexto(nuevoModelo, "Modelo");

        // Conservamos la matrícula original tal como exige el enunciado
        String matriculaOriginal = leerCampo(registros.get(posicion), 0, TAM_MATRICULA);
        registros.set(posicion, empaquetarRegistro(matriculaOriginal, marcaLimpia, modeloLimpio));

        guardarRegistros(rutaBbdd, registros);
    }

    /**
     * Devuelve todos los registros de la base de datos desempaquetados en arrays de String
     * para su visualización en la interfaz de usuario.
     *
     * @param rutaBbdd Ruta del fichero binario de datos.
     * @return Lista de arrays [matrícula, marca, modelo].
     * @throws BbddException Si ocurre un error al leer el fichero.
     */
    public static List<String[]> obtenerTodosLosRegistros(String rutaBbdd) throws BbddException {
        List<byte[]> registros = cargarRegistros(rutaBbdd);
        List<String[]> resultado = new ArrayList<>(registros.size());

        for (byte[] registro : registros) {
            resultado.add(desempaquetarRegistro(registro));
        }

        return resultado;
    }
}
