package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import modelo.Contenido;

/**
 * Portada de un contenido, dibujada por código para no depender de imágenes.
 * El color y el dibujo dependen del tipo: una nota, un micrófono o un libro.
 */
class Portada implements Icon {

    private final String tipo;
    private final int lado;

    /**
     * Crea la portada de un contenido.
     *
     * @param contenido Contenido que representa.
     * @param lado      Tamaño del cuadrado, en píxeles.
     */
    Portada(Contenido contenido, int lado) {
        this.tipo = contenido.getTipo();
        this.lado = lado;
    }

    @Override
    public int getIconWidth() {
        return lado;
    }

    @Override
    public int getIconHeight() {
        return lado;
    }

    @Override
    public void paintIcon(Component componente, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.scale(lado / 100.0, lado / 100.0); // se dibuja en 100 x 100 y se ajusta al tamaño pedido
        switch (tipo) {
            case "Podcast":
                pintarFondo(g2, Estilo.PORTADA_PODCAST);
                pintarMicrofono(g2);
                break;
            case "Audiolibro":
                pintarFondo(g2, Estilo.PORTADA_AUDIOLIBRO);
                pintarLibro(g2);
                break;
            default:
                pintarFondo(g2, Estilo.PORTADA_CANCION);
                pintarNota(g2);
                break;
        }
        g2.dispose();
    }

    private static void pintarFondo(Graphics2D g2, Color color) {
        g2.setColor(color);
        g2.fillRoundRect(0, 0, 100, 100, 20, 20);
        g2.setColor(Estilo.TEXTO);
    }

    private static void pintarNota(Graphics2D g2) {
        g2.fillOval(24, 62, 24, 18);
        g2.fillOval(54, 56, 24, 18);
        g2.fillRect(42, 28, 6, 44);
        g2.fillRect(72, 22, 6, 44);
        g2.fillPolygon(new int[] {42, 78, 78, 42}, new int[] {28, 22, 34, 40}, 4);
    }

    private static void pintarMicrofono(Graphics2D g2) {
        g2.fillRoundRect(39, 18, 22, 42, 22, 22);
        g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(28, 28, 44, 42, 180, 180);
        g2.drawLine(50, 70, 50, 82);
        g2.drawLine(38, 82, 62, 82);
    }

    private static void pintarLibro(Graphics2D g2) {
        g2.fillPolygon(new int[] {18, 47, 47, 18}, new int[] {26, 34, 78, 70}, 4);
        g2.fillPolygon(new int[] {82, 53, 53, 82}, new int[] {26, 34, 78, 70}, 4);
    }
}
