import conexion.DataBaseInitializer;
import conexion.DatosIniciales;
import conexion.MyConnection;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import util.GestorDeAudioFiles;
import vista.Estilo;
import vista.MenuPrincipal;
import vista.VentanaLoginRegistro;

/**
 * Clase principal y punto de entrada de la aplicación de streaming.
 * Inicializa la BDD SQLite, lanza la interfaz de usuario "Vista"
 * y garantiza el cierre seguro de la conexión Singleton al finalizar la ejecución.
 */
public class App {

    /**
     * Método principal que controla el flujo de inicio de la aplicación.
     *
     * @param args Con el argumento {@code consola} se abre el menú de texto del entregable 2;
     *             sin argumentos se abre la interfaz gráfica.
     */
    public static void main(String[] args) {
        // Se ejecuta al terminar el programa, sin importar desde qué ventana se cierre
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                MyConnection.cerrarConexion();
            }
        }));

        try {
            DataBaseInitializer.creacionDeTablasEnBD(MyConnection.getCon());
            GestorDeAudioFiles.inicializarCarpetaAudio();
            DatosIniciales.cargar();
        } catch (SQLException | IOException | RuntimeException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "No se pudo iniciar la aplicación: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (args.length > 0 && args[0].equals("consola")) {
            new MenuPrincipal().iniciar();
            return;
        }

        // Swing exige crear y modificar sus componentes en su propio hilo
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Estilo.aplicar();
                new VentanaLoginRegistro().setVisible(true);
            }
        });
    }
}
