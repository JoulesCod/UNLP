package vista;

import controlador.ContenidoController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.Audiolibro;
import modelo.Cancion;
import modelo.Contenido;
import modelo.EpisodioPodcast;
import modelo.Genero;

/**
 * Tabla de contenidos con filtros por tipo, género, título y autor.
 * La comparten la pantalla principal, que filtra mientras se escribe,
 * y la de búsqueda, que recién busca al presionar un botón.
 */
public class PanelContenidos extends JPanel {

    private static final String TODOS = "Todos";
    private static final String TABLA = "tabla";
    private static final String VACIO = "vacio";
    private static final String[] COLUMNAS =
            {"Título", "Autor", "Tipo", "Género", "Duración", "Me gusta", "Reproducciones"};
    private static final int[] ANCHOS = {228, 100, 88, 128, 84, 85, 127};

    private final boolean filtrarAlEscribir;
    private final ContenidoController contenidoController = new ContenidoController();

    private final JComboBox<String> cmbTipo =
            new JComboBox<>(new String[] {TODOS, "Canción", "Podcast", "Audiolibro"});
    private final JComboBox<Object> cmbGenero = new JComboBox<>();
    private final JTextField txtTitulo = new JTextField(12);
    private final JTextField txtAutor = new JTextField(12);
    private final JTable tabla;
    private final DefaultTableModel modeloTabla;

    private final CardLayout cartas = new CardLayout(); // muestra la tabla o el aviso de lista vacía
    private final JPanel panelCentral = new JPanel(cartas);
    private final JLabel lblVacio = new JLabel("", SwingConstants.CENTER);

    private List<Contenido> contenidos = new ArrayList<>();
    private List<Contenido> visibles = new ArrayList<>();
    private String mensajeVacio = "No hay contenidos.";

    /**
     * Construye el panel con la tabla vacía.
     *
     * @param filtrarAlEscribir {@code true} para aplicar los filtros ante cada cambio;
     *                          {@code false} si la ventana lee los criterios y hace la búsqueda.
     */
    public PanelContenidos(boolean filtrarAlEscribir) {
        super(new BorderLayout(0, 12));
        setBorder(Estilo.margen(8, 12));
        this.filtrarAlEscribir = filtrarAlEscribir;

        cmbGenero.addItem(TODOS);
        for (Genero genero : Genero.values()) {
            cmbGenero.addItem(genero);
        }

        JPanel filtros = new JPanel(new GridLayout(1, 4, 10, 0));
        filtros.add(crearFiltro("Título", txtTitulo));
        filtros.add(crearFiltro("Autor", txtAutor));
        filtros.add(crearFiltro("Tipo", cmbTipo));
        filtros.add(crearFiltro("Género", cmbGenero));

        modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(38);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        for (int i = 0; i < ANCHOS.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(ANCHOS[i]);
        }
        tabla.getColumnModel().getColumn(0).setCellRenderer(new CeldaTitulo());
        tabla.getTableHeader().setReorderingAllowed(false);
        ((DefaultTableCellRenderer) tabla.getTableHeader().getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.LEFT);

        add(filtros, BorderLayout.NORTH);
        Estilo.secundario(lblVacio);
        panelCentral.add(new JScrollPane(tabla), TABLA);
        panelCentral.add(lblVacio, VACIO);
        add(panelCentral, BorderLayout.CENTER);

        if (filtrarAlEscribir) {
            ManejadorFiltros manejador = new ManejadorFiltros();
            cmbTipo.addItemListener(manejador);
            cmbGenero.addItemListener(manejador);
            txtTitulo.getDocument().addDocumentListener(manejador);
            txtAutor.getDocument().addDocumentListener(manejador);
        }
    }

    /**
     * Arma un filtro con su etiqueta arriba del campo.
     */
    private static JPanel crearFiltro(String nombre, JComponent campo) {
        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setLabelFor(campo);
        Estilo.secundario(etiqueta);

        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Hace que un doble clic sobre una fila equivalga a presionar un botón.
     *
     * @param boton Botón cuya acción se ejecuta.
     */
    public void vincularDobleClic(JButton boton) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                if (evento.getClickCount() == 2 && tabla.rowAtPoint(evento.getPoint()) >= 0) {
                    boton.doClick();
                }
            }
        });
    }

    /**
     * Define el aviso que aparece en lugar de la tabla cuando la lista no tiene contenidos.
     *
     * @param mensaje Texto a mostrar.
     */
    public void setMensajeVacio(String mensaje) {
        this.mensajeVacio = mensaje;
    }

    /**
     * Devuelve los contenidos que se ven en la tabla, en el mismo orden.
     *
     * @return Copia de la lista visible.
     */
    public List<Contenido> getVisibles() {
        return new ArrayList<>(visibles);
    }

    /**
     * Reemplaza los contenidos mostrados. Si el panel filtra al escribir,
     * les aplica los filtros actuales; si no, los muestra tal como llegan.
     *
     * @param contenidos Lista de contenidos a mostrar.
     */
    public void setContenidos(List<Contenido> contenidos) {
        this.contenidos = contenidos;
        if (filtrarAlEscribir) {
            aplicarFiltros();
        } else {
            mostrar(contenidos);
        }
    }

    /**
     * Devuelve el contenido de la fila seleccionada.
     *
     * @return El contenido, o {@code null} si no hay ninguna fila seleccionada.
     */
    public Contenido getSeleccionado() {
        int fila = tabla.getSelectedRow();
        return fila >= 0 ? visibles.get(fila) : null;
    }

    /**
     * Muestra en la tabla los contenidos que cumplen los filtros.
     */
    private void aplicarFiltros() {
        mostrar(contenidoController.filtrar(contenidos, getTipo(), getGenero(), getTitulo(), getAutor()));
    }

    /**
     * Vuelve a llenar la tabla, conservando la fila seleccionada si sigue visible.
     */
    private void mostrar(List<Contenido> lista) {
        Contenido anterior = getSeleccionado();
        visibles = lista;

        // Si hay contenidos pero ninguno visible, los ocultaron los filtros
        lblVacio.setText(contenidos.isEmpty() ? mensajeVacio : "Ningún contenido coincide con los filtros.");
        cartas.show(panelCentral, visibles.isEmpty() ? VACIO : TABLA);

        modeloTabla.setRowCount(0);
        for (Contenido c : visibles) {
            modeloTabla.addRow(new Object[] {c.getNombre(), c.getArtista().getNombreUsuario(),
                c.getTipo(), c.getGenero(), formatearTiempo(c.getDuracionEnSegundos()),
                c.getCantMeGusta(), c.getReproducciones()});
            if (anterior != null && anterior.getId() == c.getId()) {
                int fila = modeloTabla.getRowCount() - 1;
                tabla.setRowSelectionInterval(fila, fila);
            }
        }
    }

    /**
     * Devuelve el título escrito.
     *
     * @return Texto del campo, vacío si no se escribió nada.
     */
    public String getTitulo() {
        return txtTitulo.getText();
    }

    /**
     * Devuelve el autor escrito.
     *
     * @return Texto del campo, vacío si no se escribió nada.
     */
    public String getAutor() {
        return txtAutor.getText();
    }

    /**
     * Devuelve el género elegido.
     *
     * @return El género, o {@code null} si está elegido "Todos".
     */
    public Genero getGenero() {
        Object elegido = cmbGenero.getSelectedItem();
        return elegido instanceof Genero ? (Genero) elegido : null;
    }

    /**
     * Traduce la opción del combo a la clase del modelo que representa.
     *
     * @return La clase del tipo elegido, o {@code null} si está elegido "Todos".
     */
    public Class<? extends Contenido> getTipo() {
        switch (cmbTipo.getSelectedIndex()) {
            case 1: return Cancion.class;
            case 2: return EpisodioPodcast.class;
            case 3: return Audiolibro.class;
            default: return null;
        }
    }

    /**
     * Expresa una cantidad de segundos como {@code mm:ss}.
     *
     * @param segundos Cantidad de segundos.
     * @return Texto con minutos y segundos.
     */
    static String formatearTiempo(int segundos) {
        return String.format("%02d:%02d", segundos / 60, segundos % 60);
    }

    /**
     * Celda de la columna "Título": agrega la portada a la izquierda del texto.
     */
    private class CeldaTitulo extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean elegida,
                boolean conFoco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, elegida, conFoco, fila, columna);
            setIcon(new Portada(visibles.get(fila), 26));
            setIconTextGap(10);
            return this;
        }
    }

    /**
     * Aplica los filtros cada vez que cambia un combo o un campo de texto.
     */
    private class ManejadorFiltros implements ItemListener, DocumentListener {
        @Override
        public void itemStateChanged(ItemEvent evento) {
            if (evento.getStateChange() == ItemEvent.SELECTED) {
                aplicarFiltros();
            }
        }

        @Override
        public void insertUpdate(DocumentEvent evento) {
            aplicarFiltros();
        }

        @Override
        public void removeUpdate(DocumentEvent evento) {
            aplicarFiltros();
        }

        @Override
        public void changedUpdate(DocumentEvent evento) {
            aplicarFiltros();
        }
    }
}
