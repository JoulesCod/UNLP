package conexion;

import dao.ContenidoDAO;
import dao.Factory;
import dao.UsuarioDAO;
import modelo.Audiolibro;
import modelo.Cancion;
import modelo.Contenido;
import modelo.EpisodioPodcast;
import modelo.Genero;
import modelo.UsuarioCreador;

/**
 * Carga el catálogo de ejemplo al iniciar la aplicación, sin repetir lo que ya está cargado.
 * En la base de datos se guarda la ruta relativa de cada archivo, que debe estar en la carpeta {@code audio}.
 */
public class DatosIniciales {

    private DatosIniciales() { }

    /**
     * Inserta los creadores y contenidos de ejemplo que todavía no estén en la base de datos.
     */
    public static void cargar() {
        ContenidoDAO contenidoDAO = Factory.getContenidoDAO();
        UsuarioCreador musica = obtenerCreador("Olivia Arte", "Olivia", "Arte", "olivia.arte@ejemplo.com");
        UsuarioCreador voces = obtenerCreador("Stanislao", "Stanislao", "Sosa", "stanislao@ejemplo.com");
        UsuarioCreador seb = obtenerCreador("Seb", "Sebastian", "Villena", "seb@ejemplo.com");

        guardar(contenidoDAO, new Cancion("RE LOCO", 6, Genero.TRAP, musica,
                "Letra no disponible", true), "audio/RE LOCO.mp3");
        guardar(contenidoDAO, new Cancion("La Rompe 1", 10, Genero.TRAP, musica,
                "Letra no disponible", true), "audio/La Rompe 1.mp3");
        guardar(contenidoDAO, new Cancion("La Rompe 2", 14, Genero.TRAP, musica,
                "Letra no disponible", true), "audio/La Rompe 2.mp3");
        guardar(contenidoDAO, new Cancion("The Best Profe", 34, Genero.HIP_HOP, seb,
                "Soy el mejor profe, no lo voy a negar YEAH...", true), "audio/sebastian-villena.mp3");
        guardar(contenidoDAO, new Audiolibro("Shadow Slave - Capítulo 1", 683, Genero.ENTRETENIMIENTO, voces,
                "Narrador no especificado", "Sinopsis no disponible", 1), "audio/shadow-slave-capitulo-1.mp3");
        guardar(contenidoDAO, new EpisodioPodcast("Historias del puerto", 62, Genero.HISTORIA, voces,
                "Cómo creció la ciudad alrededor del puerto.", "Ana Ruiz", 1), "audio/historias-del-puerto.mp3");
        // Sin archivo a propósito: permite ver el aviso de la aplicación cuando falta un audio
        guardar(contenidoDAO, new Audiolibro("El faro apagado", 1200, Genero.TERROR, voces,
                "Stanislao Sosa", "Un farero recibe señales de un barco que no existe.", 8), "audio/el-faro-apagado.mp3");
    }

    private static UsuarioCreador obtenerCreador(String nombreUsuario, String nombre, String apellido,
            String email) {
        UsuarioDAO usuarioDAO = Factory.getUsuarioDAO();
        if (usuarioDAO.buscarPorNombreUsuario(nombreUsuario) instanceof UsuarioCreador) {
            return (UsuarioCreador) usuarioDAO.buscarPorNombreUsuario(nombreUsuario);
        }
        UsuarioCreador creador = new UsuarioCreador(nombreUsuario, nombre, apellido,
                email, "Ejemplo123");
        usuarioDAO.guardar(creador);
        return creador;
    }

    private static void guardar(ContenidoDAO contenidoDAO, Contenido contenido, String rutaAudio) {
        if (contenidoDAO.buscarPorNombreYCreador(contenido.getNombre(), contenido.getArtista().getId()) == null) {
            contenido.setRutaAudio(rutaAudio);
            contenidoDAO.guardar(contenido);
        }
    }
}
