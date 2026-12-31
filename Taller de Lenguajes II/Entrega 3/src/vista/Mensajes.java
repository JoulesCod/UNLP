package vista;

import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Muestra los mensajes de la aplicación con un formato único en todas las ventanas.
 */
class Mensajes {

    private Mensajes() { }

    /**
     * Muestra un mensaje de error.
     *
     * @param ventana Ventana sobre la que aparece el mensaje.
     * @param texto   Descripción del error.
     */
    static void error(Component ventana, String texto) {
        JOptionPane.showMessageDialog(ventana, texto, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param ventana Ventana sobre la que aparece el mensaje.
     * @param texto   Mensaje a mostrar.
     */
    static void informar(Component ventana, String texto) {
        JOptionPane.showMessageDialog(ventana, texto, "Aviso", JOptionPane.INFORMATION_MESSAGE);
    }
}
