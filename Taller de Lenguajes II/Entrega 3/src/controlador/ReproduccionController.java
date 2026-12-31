package controlador;

import dao.Factory;
import dao.ReproduccionDAO;
import java.io.IOException;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import modelo.Contenido;
import modelo.UsuarioConsumidor;
import util.GestorDeAudioFiles;
import util.ReproductorAudio;

/**
 * Controlador que prepara el audio de un contenido y registra sus reproducciones.
 */
public class ReproduccionController {

    private ReproduccionDAO reproduccionDAO;

    /**
     * Constructor que inicializa el DAO a través de la fábrica Factory
     */
    public ReproduccionController() {
        this.reproduccionDAO = Factory.getReproduccionDAO();
    }

    /**
     * Lee del disco el archivo de audio del contenido y lo deja listo para reproducir.
     * No accede a la base de datos, por lo que se puede ejecutar en un hilo secundario.
     *
     * @param contenido Contenido a reproducir
     * @return Reproductor con el audio cargado
     * @throws IOException Si no tiene archivo, no se puede leer o no se puede reproducir.
     *                     El mensaje es apto para mostrar al usuario
     */
    public ReproductorAudio cargarAudio(Contenido contenido) throws IOException {
        String ruta = contenido.getRutaAudio();
        if (ruta == null) {
            throw new IOException(
                    "'" + contenido.getNombre() + "' no tiene un archivo de audio asociado.");
        }
        try {
            return new ReproductorAudio(GestorDeAudioFiles.leerAudio(ruta));
        } catch (IOException e) {
            throw new IOException("No se pudo leer el archivo '" + ruta + "'.", e);
        } catch (UnsupportedAudioFileException e) {
            throw new IOException("El formato de '" + ruta + "' no es compatible.", e);
        } catch (LineUnavailableException | IllegalArgumentException e) {
            throw new IOException("No hay una salida de sonido disponible.", e);
        }
    }

    /**
     * Registra que el usuario escuchó el contenido, en el modelo y en la base de datos.
     *
     * @param usuario Usuario que escucha
     * @param contenido Contenido escuchado
     */
    public void registrarReproduccion(UsuarioConsumidor usuario, Contenido contenido) {
        reproduccionDAO.registrar(usuario.getId(), contenido.getId());
        usuario.reproducirContenido(contenido);
    }
}
