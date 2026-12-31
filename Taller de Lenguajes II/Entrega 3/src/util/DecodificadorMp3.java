package util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.UnsupportedAudioFileException;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.decoder.SampleBuffer;

/**
 * Convierte un MP3 en audio sin comprimir (PCM), el único que {@code javax.sound} sabe reproducir.
 * Usa la librería JLayer, que está en la carpeta {@code lib}.
 */
class DecodificadorMp3 {

    private static final int BITS_POR_MUESTRA = 16;

    private DecodificadorMp3() { }

    /**
     * Decodifica un archivo MP3 completo. Un MP3 está formado por cuadros (frames)
     * que se descomprimen de a uno hasta llegar al final.
     *
     * @param mp3 Bytes del archivo MP3.
     * @return Audio PCM listo para reproducir.
     * @throws UnsupportedAudioFileException Si los datos no son un MP3 válido.
     * @throws IOException Si falla la escritura del resultado en memoria.
     */
    static AudioInputStream decodificar(byte[] mp3) throws UnsupportedAudioFileException, IOException {
        Bitstream entrada = new Bitstream(new ByteArrayInputStream(mp3));
        Decoder decodificador = new Decoder();
        ByteArrayOutputStream pcm = new ByteArrayOutputStream();
        try {
            Header cuadro = entrada.readFrame();
            while (cuadro != null) {
                SampleBuffer muestras = (SampleBuffer) decodificador.decodeFrame(cuadro, entrada);
                pcm.write(aBytes(muestras));
                entrada.closeFrame();
                cuadro = entrada.readFrame();
            }
        } catch (JavaLayerException | ArrayIndexOutOfBoundsException e) {
            throw new UnsupportedAudioFileException("El archivo no es un MP3 válido.");
        }
        if (pcm.size() == 0) {
            throw new UnsupportedAudioFileException("El archivo no contiene audio MP3.");
        }

        int canales = decodificador.getOutputChannels();
        AudioFormat formato = new AudioFormat(
                decodificador.getOutputFrequency(), BITS_POR_MUESTRA, canales, true, false);
        byte[] datos = pcm.toByteArray();
        return new AudioInputStream(new ByteArrayInputStream(datos), formato,
                datos.length / formato.getFrameSize());
    }

    /**
     * Separa cada muestra de 16 bits en dos bytes, primero el menos significativo.
     */
    private static byte[] aBytes(SampleBuffer muestras) {
        short[] origen = muestras.getBuffer();
        byte[] bytes = new byte[muestras.getBufferLength() * 2];
        for (int i = 0; i < muestras.getBufferLength(); i++) {
            bytes[2 * i] = (byte) origen[i];
            bytes[2 * i + 1] = (byte) (origen[i] >> 8);
        }
        return bytes;
    }
}
