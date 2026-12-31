package util;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Clase utilitaria para gestionar la lectura y consulta de archivos de audio
 * almacenados localmente en el directorio relativo {@code audio} mediante {@code java.nio.file}.
 */
public class GestorDeAudioFiles {

    /**
     * Ruta relativa a la carpeta donde se alojan los archivos de audio.
     */
    public static final Path CARPETA_AUDIO = Path.of("audio");

    /**
     * Crea el directorio indicado (y sus directorios padre si hiciera falta) en caso de no existir.
     *
     * @param carpeta Ruta del directorio a crear.
     * @throws IOException Si ocurre un error de entrada/salida al crear la carpeta.
     */
    public static void crearCarpeta(Path carpeta) throws IOException {
        Files.createDirectories(carpeta);
    }

    /**
     * Asegura que la carpeta por defecto {@code audio} exista en el directorio de trabajo.
     *
     * @throws IOException Si ocurre un error al inicializar el directorio.
     */
    public static void inicializarCarpetaAudio() throws IOException {
        crearCarpeta(CARPETA_AUDIO);
    }

    /**
     * Construye una ruta relativa dentro de la carpeta {@code audio} a partir del nombre del archivo.
     *
     * @param nombreArchivo Nombre del archivo de audio (por ejemplo, {@code "cancion.mp3"}).
     * @return Objeto {@link Path} relativo apuntando a {@code audio/<nombreArchivo>}.
     */
    public static Path obtenerRutaRelativa(String nombreArchivo) {
        return CARPETA_AUDIO.resolve(nombreArchivo);
    }

    /**
     * Verifica si el archivo de audio existe en disco y corresponde a un archivo regular.
     *
     * @param ruta Ruta del archivo a verificar.
     * @return {@code true} si existe y es un archivo regular; {@code false} en caso contrario.
     */
    public static boolean existeAudio(Path ruta) {
        return ruta != null && Files.exists(ruta) && Files.isRegularFile(ruta);
    }

    /**
     * Lista todos los archivos {@code .mp3} presentes en la carpeta indicada, ordenados alfabéticamente.
     *
     * @param carpeta Directorio donde buscar los archivos de audio.
     * @return Lista de {@link Path} encontrados (vacía si el directorio no existe).
     * @throws IOException Si ocurre un error al recorrer el directorio.
     */
    public static List<Path> listarMp3(Path carpeta) throws IOException {
        List<Path> archivos = new ArrayList<>();
        if (!Files.exists(carpeta)) {
            return archivos;
        }
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(carpeta, "*.mp3")) {
            for (Path archivo : ds) {
                archivos.add(archivo);
            }
        }
        Collections.sort(archivos);
        return archivos;
    }

    /**
     * Lee todos los bytes de un archivo de audio binario desde disco.
     *
     * @param ruta Ruta del archivo de audio a leer.
     * @return Arreglo de bytes ({@code byte[]}) con el contenido del audio.
     * @throws IOException Si el archivo no existe o falla la lectura.
     */
    public static byte[] leerAudio(Path ruta) throws IOException {
        return Files.readAllBytes(ruta);
    }

    /**
     * Lee todos los bytes de un archivo de audio a partir de su ruta relativa guardada como texto.
     *
     * @param rutaTexto Ruta relativa almacenada en la base de datos (o nombre de archivo dentro de {@code audio}).
     * @return Arreglo de bytes ({@code byte[]}) con el contenido del audio.
     * @throws IOException Si la ruta está vacía, el archivo no existe o falla la lectura.
     */
    public static byte[] leerAudio(String rutaTexto) throws IOException {
        if (rutaTexto == null || rutaTexto.isBlank()) {
            throw new IOException("La ruta del archivo de audio está vacía.");
        }
        Path ruta = Path.of(rutaTexto);
        if (!Files.exists(ruta)) {
            ruta = obtenerRutaRelativa(rutaTexto);
        }
        return leerAudio(ruta);
    }

    /**
     * Lee todos los archivos {@code .mp3} de una carpeta y devuelve sus bytes en memoria.
     *
     * @param carpeta Directorio desde el cual leer los audios.
     * @return Lista de arreglos de bytes correspondientes a cada archivo {@code .mp3}.
     * @throws IOException Si ocurre un error de lectura.
     */
    public static List<byte[]> leerAudios(Path carpeta) throws IOException {
        List<byte[]> audios = new ArrayList<>();
        for (Path archivo : listarMp3(carpeta)) {
            audios.add(leerAudio(archivo));
        }
        return audios;
    }
}
