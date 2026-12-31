package controlador;

import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Consumer;
import modelo.UsuarioConsumidor;

/**
 * Controlador que emite publicidades cada cierto intervalo a los usuarios cuyo plan las incluye.
 * Usa un {@link Timer}, que ejecuta la tarea en un hilo propio distinto al de la interfaz gráfica.
 */
public class PublicidadController {

    private static final long INTERVALO_MS = 20_000;

    private static final String[] PUBLICIDADES = {
        "Pasate al Plan Pago y escuchá sin publicidad.",
        "¿Ya armaste tu playlist para estudiar? Creala desde la pantalla principal.",
        "Descubrí podcasts y audiolibros nuevos en la pantalla de búsqueda."
    };

    private Timer timer;
    private int siguiente = 0;

    /**
     * Empieza a emitir publicidades. No hace nada si el plan del usuario no tiene publicidad.
     *
     * @param usuario Usuario que inició sesión
     * @param receptor Recibe el texto de cada publicidad. Se lo invoca desde el hilo del
     *                 temporizador, así que la vista debe pasar al hilo de Swing para mostrarlo.
     */
    public void iniciar(UsuarioConsumidor usuario, Consumer<String> receptor) {
        detener();
        if (!usuario.getPlan().tienePublicidad()) {
            return;
        }
        timer = new Timer("publicidad", true); // hilo daemon: no impide cerrar la aplicación
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                receptor.accept(PUBLICIDADES[siguiente]);
                siguiente = (siguiente + 1) % PUBLICIDADES.length;
            }
        }, INTERVALO_MS, INTERVALO_MS);
    }

    /**
     * Deja de emitir publicidades y termina el hilo del temporizador.
     */
    public void detener() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}
