package util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Reproduce un audio ya leído del disco usando un {@link Clip} de {@code javax.sound}.
 * El {@code Clip} suena en su propio hilo, por lo que la interfaz gráfica no se bloquea.
 */
public class ReproductorAudio {

    private static final double MICROSEGUNDOS = 1_000_000.0;

    private final Clip clip;

    /**
     * Prepara el audio para reproducirlo. No empieza a sonar hasta llamar a {@link #reproducir()}.
     *
     * @param datos Bytes del archivo de audio.
     * @throws UnsupportedAudioFileException Si el formato no es compatible.
     * @throws IOException Si los datos no se pueden leer.
     * @throws LineUnavailableException Si no hay una salida de sonido disponible.
     */
    public ReproductorAudio(byte[] datos)
            throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        try (AudioInputStream audio = abrir(datos)) {
            this.clip = AudioSystem.getClip();
            this.clip.open(audio);
        }
    }

    /**
     * Abre el audio con {@code javax.sound} (WAV) y, si no reconoce el formato, prueba como MP3.
     */
    private static AudioInputStream abrir(byte[] datos) throws UnsupportedAudioFileException, IOException {
        try {
            return AudioSystem.getAudioInputStream(new ByteArrayInputStream(datos));
        } catch (UnsupportedAudioFileException e) {
            return DecodificadorMp3.decodificar(datos);
        }
    }

    /**
     * Empieza o continúa la reproducción. Si el audio había terminado, vuelve al principio.
     */
    public void reproducir() {
        if (haTerminado()) {
            clip.setFramePosition(0);
        }
        clip.start();
    }

    /**
     * Pausa la reproducción y conserva la posición.
     */
    public void pausar() {
        clip.stop();
    }

    /**
     * Detiene la reproducción y vuelve al principio.
     */
    public void detener() {
        clip.stop();
        clip.setFramePosition(0);
    }

    /**
     * Mueve la reproducción a un segundo determinado, sin salirse de la duración del audio.
     *
     * @param segundo Segundo de destino.
     */
    public void irA(double segundo) {
        double destino = Math.max(0, Math.min(segundo, getDuracion()));
        clip.setMicrosecondPosition((long) (destino * MICROSEGUNDOS));
    }

    /**
     * Indica si el audio está sonando.
     *
     * @return {@code true} si está en reproducción.
     */
    public boolean estaReproduciendo() {
        return clip.isRunning();
    }

    /**
     * Indica si la reproducción llegó al final.
     *
     * @return {@code true} si ya no queda audio por reproducir.
     */
    public boolean haTerminado() {
        return clip.getFramePosition() >= clip.getFrameLength();
    }

    /**
     * Devuelve el punto actual de la reproducción.
     *
     * @return Posición en segundos.
     */
    public double getPosicion() {
        return Math.min(clip.getMicrosecondPosition() / MICROSEGUNDOS, getDuracion());
    }

    /**
     * Devuelve la duración real del archivo.
     *
     * @return Duración en segundos.
     */
    public double getDuracion() {
        return clip.getMicrosecondLength() / MICROSEGUNDOS;
    }

    /**
     * Cambia el volumen. No hace nada si la salida de sonido no permite ajustarlo.
     *
     * @param porcentaje Volumen de 0 (silencio) a 100 (original).
     */
    public void setVolumen(int porcentaje) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl ganancia = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        // El control trabaja en decibeles, una escala logarítmica: 100 % son 0 dB y 50 % son -6 dB
        double decibeles = porcentaje <= 0 ? ganancia.getMinimum() : 20 * Math.log10(porcentaje / 100.0);
        ganancia.setValue((float) Math.max(ganancia.getMinimum(), Math.min(decibeles, 0)));
    }

    /**
     * Detiene el sonido y libera la salida de audio. Después de esto el objeto no se puede reutilizar.
     */
    public void cerrar() {
        clip.stop();
        clip.close();
    }
}
