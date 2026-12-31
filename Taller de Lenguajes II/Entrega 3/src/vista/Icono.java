package vista;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Íconos de los botones, dibujados por código para no depender de archivos de imagen.
 * Usan el color de texto del botón en el que están.
 */
enum Icono implements Icon {
    /** Triángulo que apunta a la derecha. */
    REPRODUCIR,
    /** Dos barras verticales. */
    PAUSAR,
    /** Cuadrado. */
    DETENER,
    /** Corazón. */
    ME_GUSTA,
    /** Flecha hacia abajo de los combos. */
    DESPLEGAR,
    /** Triángulo hacia la izquierda con una barra. */
    ANTERIOR,
    /** Triángulo hacia la derecha con una barra. */
    SIGUIENTE,
    /** Parlante. */
    VOLUMEN;

    private static final int LADO = 12;

    @Override
    public int getIconWidth() {
        return LADO;
    }

    @Override
    public int getIconHeight() {
        return LADO;
    }

    @Override
    public void paintIcon(Component componente, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(componente.isEnabled() ? componente.getForeground() : Estilo.TEXTO_SECUNDARIO);
        g2.translate(x, y);
        switch (this) {
            case REPRODUCIR:
                g2.fillPolygon(new int[] {1, 11, 1}, new int[] {0, 6, 12}, 3);
                break;
            case PAUSAR:
                g2.fillRect(1, 1, 4, 10);
                g2.fillRect(7, 1, 4, 10);
                break;
            case DETENER:
                g2.fillRect(1, 1, 10, 10);
                break;
            case DESPLEGAR:
                g2.fillPolygon(new int[] {1, 11, 6}, new int[] {3, 3, 9}, 3);
                break;
            case ANTERIOR:
                g2.fillRect(1, 1, 2, 10);
                g2.fillPolygon(new int[] {11, 3, 11}, new int[] {1, 6, 11}, 3);
                break;
            case SIGUIENTE:
                g2.fillRect(9, 1, 2, 10);
                g2.fillPolygon(new int[] {1, 9, 1}, new int[] {1, 6, 11}, 3);
                break;
            case VOLUMEN:
                g2.fillRect(0, 4, 4, 4);
                g2.fillPolygon(new int[] {3, 7, 7, 3}, new int[] {4, 0, 12, 8}, 4);
                g2.drawArc(6, 3, 4, 6, -80, 160);
                break;
            default: // corazón: dos círculos y un triángulo
                g2.fillOval(0, 1, 6, 6);
                g2.fillOval(6, 1, 6, 6);
                g2.fillPolygon(new int[] {0, 12, 6}, new int[] {5, 5, 12}, 3);
                break;
        }
        g2.dispose();
    }
}
