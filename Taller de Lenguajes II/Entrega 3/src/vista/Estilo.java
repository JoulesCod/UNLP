package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicSliderUI;

/**
 * Reúne los colores, las fuentes y los bordes de la interfaz gráfica.
 * {@link #aplicar()} los registra en {@link UIManager}, de donde los toma cada componente
 * de Swing al crearse. Por eso las ventanas no repiten colores y para cambiar la paleta
 * alcanza con modificar esta clase.
 */
public final class Estilo {

    /** Fondo de las ventanas. */
    static final Color FONDO = new ColorUIResource(0x15131F);
    /** Fondo de campos, tablas y panel lateral. */
    static final Color PANEL = new ColorUIResource(0x1F1C2E);
    /** Fondo de los botones y de las filas alternadas. */
    static final Color REALCE = new ColorUIResource(0x29253C);
    /** Líneas de los bordes. */
    static final Color BORDE = new ColorUIResource(0x3B3654);
    /** Texto principal. */
    static final Color TEXTO = new ColorUIResource(0xF1EFFA);
    /** Texto complementario. */
    static final Color TEXTO_SECUNDARIO = new ColorUIResource(0xABA6C4);
    /** Acción principal y elementos seleccionados. */
    static final Color ACENTO = new ColorUIResource(0xA78BFA);
    /** Texto sobre el color de acento. */
    static final Color SOBRE_ACENTO = new ColorUIResource(0x1A1333);
    /** Fondo del aviso de publicidad. */
    static final Color PUBLICIDAD = new ColorUIResource(0xFAC775);
    /** Texto del aviso de publicidad. */
    static final Color SOBRE_PUBLICIDAD = new ColorUIResource(0x412402);

    /** Fondo de la portada de las canciones. */
    static final Color PORTADA_CANCION = new ColorUIResource(0x5B3FB8);
    /** Fondo de la portada de los podcasts. */
    static final Color PORTADA_PODCAST = new ColorUIResource(0x1F7A66);
    /** Fondo de la portada de los audiolibros. */
    static final Color PORTADA_AUDIOLIBRO = new ColorUIResource(0x9A5B1E);

    private static final Font FUENTE = new FontUIResource("Segoe UI", Font.PLAIN, 14);

    private Estilo() { }

    /**
     * Registra el estilo para toda la aplicación.
     * Debe llamarse una sola vez, antes de crear la primera ventana.
     */
    public static void aplicar() {
        // Se recorre una copia de las claves porque put() modifica la tabla original
        for (Object clave : new ArrayList<>(UIManager.getLookAndFeelDefaults().keySet())) {
            if (clave.toString().endsWith(".font")) {
                UIManager.put(clave, FUENTE);
            }
        }
        // El aspecto "Metal" dibuja degradados propios; las versiones básicas respetan estos colores
        UIManager.put("ButtonUI", BotonUI.class.getName());
        UIManager.put("ComboBoxUI", ComboUI.class.getName());
        UIManager.put("SliderUI", DeslizadorUI.class.getName());
        UIManager.put("ScrollBarUI", "javax.swing.plaf.basic.BasicScrollBarUI");
        UIManager.put("SplitPaneUI", "javax.swing.plaf.basic.BasicSplitPaneUI");
        UIManager.put("ProgressBarUI", "javax.swing.plaf.basic.BasicProgressBarUI");

        colores("Panel", FONDO, TEXTO);
        colores("OptionPane", FONDO, TEXTO);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        colores("Label", FONDO, TEXTO);
        colores("Button", REALCE, TEXTO);
        colores("Viewport", PANEL, TEXTO);
        colores("ScrollPane", PANEL, TEXTO);
        colores("SplitPane", FONDO, TEXTO);
        colores("Slider", FONDO, ACENTO);
        colores("ProgressBar", REALCE, ACENTO);
        String[] seleccionables = {"TextField", "PasswordField", "ComboBox", "List", "Table"};
        for (String componente : seleccionables) {
            colores(componente, PANEL, TEXTO);
            UIManager.put(componente + ".selectionBackground", ACENTO);
            UIManager.put(componente + ".selectionForeground", SOBRE_ACENTO);
            UIManager.put(componente + ".caretForeground", TEXTO);
        }
        UIManager.put("Table.alternateRowColor", REALCE);
        colores("TableHeader", FONDO, TEXTO_SECUNDARIO);

        Border linea = BorderFactory.createLineBorder(BORDE);
        Border campo = BorderFactory.createCompoundBorder(linea, margen(5, 8));
        borde("TextField.border", campo);
        borde("PasswordField.border", campo);
        borde("ComboBox.border", linea);
        borde("ScrollPane.border", linea);
        borde("Table.scrollPaneBorder", linea);
        borde("SplitPane.border", margen(0, 0));
        borde("SplitPaneDivider.border", margen(0, 0));
        borde("ProgressBar.border", margen(0, 0));
        borde("Button.border", margen(8, 14));
        borde("TableHeader.cellBorder", margen(8, 10));
        String[] celdas = {"Table.cellNoFocusBorder", "Table.focusCellHighlightBorder",
            "Table.focusSelectedCellHighlightBorder", "List.cellNoFocusBorder",
            "List.focusCellHighlightBorder", "List.focusSelectedCellHighlightBorder"};
        for (String celda : celdas) {
            borde(celda, margen(0, 10));
        }
        UIManager.put("ComboBox.padding", new InsetsUIResource(4, 6, 4, 6));

        UIManager.put("ScrollBar.thumb", BORDE);
        UIManager.put("ScrollBar.thumbShadow", BORDE);
        UIManager.put("ScrollBar.thumbHighlight", BORDE);
        UIManager.put("ScrollBar.thumbDarkShadow", TEXTO_SECUNDARIO);
        UIManager.put("ScrollBar.track", PANEL);
    }

    /**
     * Destaca con el color de acento la acción más importante de una ventana.
     *
     * @param boton Botón a destacar.
     */
    static void botonPrincipal(JButton boton) {
        boton.setBackground(ACENTO);
        boton.setForeground(SOBRE_ACENTO);
    }

    /**
     * Agranda una etiqueta y la pone en negrita.
     *
     * @param etiqueta Etiqueta que se usa como título.
     */
    static void titulo(JLabel etiqueta) {
        etiqueta.setFont(FUENTE.deriveFont(Font.BOLD, 20f));
    }

    /**
     * Muestra una etiqueta más chica y con menos contraste, para datos complementarios.
     *
     * @param etiqueta Etiqueta con información secundaria.
     */
    static void secundario(JLabel etiqueta) {
        etiqueta.setFont(FUENTE.deriveFont(13f));
        etiqueta.setForeground(TEXTO_SECUNDARIO);
    }

    /**
     * Crea un margen transparente.
     *
     * @param vertical   Píxeles arriba y abajo.
     * @param horizontal Píxeles a cada costado.
     * @return El borde vacío.
     */
    static Border margen(int vertical, int horizontal) {
        return BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal);
    }

    private static void colores(String componente, Color fondo, Color texto) {
        UIManager.put(componente + ".background", fondo);
        UIManager.put(componente + ".foreground", texto);
    }

    private static void borde(String clave, Border borde) {
        UIManager.put(clave, new BorderUIResource(borde));
    }

    /**
     * Reemplaza la flecha con relieve de los combos por una plana. Es pública porque la crea Swing.
     */
    public static class ComboUI extends BasicComboBoxUI {

        /**
         * Método que Swing invoca para obtener el dibujante de cada combo.
         *
         * @param componente Combo que se va a dibujar.
         * @return Un nuevo dibujante.
         */
        public static ComponentUI createUI(JComponent componente) {
            return new ComboUI();
        }

        @Override
        protected JButton createArrowButton() {
            JButton flecha = new JButton(Icono.DESPLEGAR);
            flecha.setBackground(PANEL);
            flecha.setBorder(margen(0, 0));
            return flecha;
        }
    }

    /**
     * Dibuja el control de volumen: una línea fina con un círculo. Es pública porque la crea Swing.
     */
    public static class DeslizadorUI extends BasicSliderUI {

        private static final int DIAMETRO = 14;
        private static final int GROSOR = 4;

        /**
         * Construye el dibujante de un control deslizante.
         *
         * @param deslizador Control que se va a dibujar.
         */
        public DeslizadorUI(JSlider deslizador) {
            super(deslizador);
        }

        /**
         * Método que Swing invoca para obtener el dibujante de cada control.
         *
         * @param componente Control que se va a dibujar.
         * @return Un nuevo dibujante.
         */
        public static ComponentUI createUI(JComponent componente) {
            return new DeslizadorUI((JSlider) componente);
        }

        @Override
        protected Dimension getThumbSize() {
            return new Dimension(DIAMETRO, DIAMETRO);
        }

        @Override
        public void paintTrack(Graphics g) {
            int y = trackRect.y + (trackRect.height - GROSOR) / 2;
            g.setColor(BORDE);
            g.fillRect(trackRect.x, y, trackRect.width, GROSOR);
            g.setColor(ACENTO);
            g.fillRect(trackRect.x, y, thumbRect.x + DIAMETRO / 2 - trackRect.x, GROSOR);
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(slider.hasFocus() ? TEXTO : ACENTO);
            g2.fillOval(thumbRect.x, thumbRect.y, DIAMETRO - 1, DIAMETRO - 1);
            g2.dispose();
        }

        @Override
        public void paintFocus(Graphics g) {
            // El foco se indica con el color del círculo
        }
    }

    /**
     * Dibuja los botones planos y con esquinas redondeadas. Es pública porque la crea Swing.
     */
    public static class BotonUI extends BasicButtonUI {

        private static final int CURVA = 12;

        /**
         * Método que Swing invoca para obtener el dibujante de cada botón.
         *
         * @param componente Botón que se va a dibujar.
         * @return Un nuevo dibujante.
         */
        public static ComponentUI createUI(JComponent componente) {
            return new BotonUI();
        }

        @Override
        protected void installDefaults(AbstractButton boton) {
            super.installDefaults(boton);
            boton.setOpaque(false); // las esquinas dejan ver el fondo de la ventana
            boton.setRolloverEnabled(true);
            boton.setMargin(new Insets(0, 0, 0, 0));
        }

        @Override
        public void paint(Graphics g, JComponent componente) {
            AbstractButton boton = (AbstractButton) componente;
            Color fondo = esPredeterminado(boton) ? ACENTO : boton.getBackground();
            if (!boton.isEnabled()) {
                fondo = PANEL;
            } else if (boton.getModel().isPressed()) {
                fondo = fondo.darker();
            } else if (boton.getModel().isRollover()) {
                fondo = mezclar(fondo, TEXTO);
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, boton.getWidth(), boton.getHeight(), CURVA, CURVA);
            if (boton.hasFocus()) { // indica dónde está el foco a quien navega con el teclado
                g2.setColor(TEXTO);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, boton.getWidth() - 3, boton.getHeight() - 3, CURVA, CURVA);
            }
            g2.dispose();
            super.paint(g, componente);
        }

        @Override
        protected void paintButtonPressed(Graphics g, AbstractButton boton) {
            // El color de "presionado" ya se eligió en paint()
        }

        @Override
        protected void paintText(Graphics g, AbstractButton boton, Rectangle lugar, String texto) {
            Color color = esPredeterminado(boton) ? SOBRE_ACENTO : boton.getForeground();
            g.setColor(boton.isEnabled() ? color : TEXTO_SECUNDARIO);
            BasicGraphicsUtils.drawString(boton, (Graphics2D) g, texto,
                    lugar.x, lugar.y + g.getFontMetrics().getAscent());
        }

        /** Indica si es el botón que se activa con Enter, como "Aceptar" en los avisos. */
        private static boolean esPredeterminado(AbstractButton boton) {
            return boton instanceof JButton && ((JButton) boton).isDefaultButton();
        }

        private static Color mezclar(Color base, Color otro) {
            return new Color((base.getRed() * 6 + otro.getRed()) / 7,
                    (base.getGreen() * 6 + otro.getGreen()) / 7,
                    (base.getBlue() * 6 + otro.getBlue()) / 7);
        }
    }
}
