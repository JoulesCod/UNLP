package vista;

import controlador.ContenidoController;
import controlador.MeGustaController;
import dao.DAOException;
import excepciones.BusquedaContenidoInvalidaException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import modelo.Contenido;
import modelo.UsuarioConsumidor;

/**
 * Pantalla de búsqueda: busca en todo el catálogo según los criterios indicados y permite reproducir,
 * marcar con me gusta o agregar a una playlist el contenido elegido.
 */
public class VentanaBusqueda extends JDialog {

    private final VentanaPrincipal principal;
    private final UsuarioConsumidor usuario;
    private final ContenidoController contenidoController = new ContenidoController();
    private final MeGustaController meGustaController = new MeGustaController();

    private final PanelContenidos panelContenidos = new PanelContenidos(false);
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnMeGusta = new JButton("Me gusta / Ya no me gusta");
    private final JButton btnAgregar = new JButton("Agregar a playlist");
    private final JButton btnReproducir = new JButton("Reproducir");

    private List<Contenido> resultados;

    /**
     * Construye la ventana con todo el catálogo a la vista.
     *
     * @param principal Ventana principal, a la que se avisa cuando cambian las listas.
     * @param usuario   Usuario que inició sesión.
     */
    public VentanaBusqueda(VentanaPrincipal principal, UsuarioConsumidor usuario) {
        super(principal, "Buscar contenidos", true);
        this.principal = principal;
        this.usuario = usuario;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        btnReproducir.setIcon(Icono.REPRODUCIR);
        btnMeGusta.setIcon(Icono.ME_GUSTA);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnBuscar);
        botones.add(btnMeGusta);
        botones.add(btnAgregar);
        botones.add(btnReproducir);
        botones.setBorder(Estilo.margen(4, 8));
        add(panelContenidos, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        ManejadorAcciones manejador = new ManejadorAcciones();
        btnBuscar.addActionListener(manejador);
        getRootPane().setDefaultButton(btnBuscar); // Enter en los campos también busca
        btnMeGusta.addActionListener(manejador);
        btnAgregar.addActionListener(manejador);
        btnReproducir.addActionListener(manejador);

        panelContenidos.vincularDobleClic(btnReproducir);
        panelContenidos.setMensajeVacio("No se encontraron contenidos. Probá con otros criterios.");
        resultados = contenidoController.listarTodos();
        panelContenidos.setContenidos(resultados);
        setSize(940, 500);
        setLocationRelativeTo(principal);
    }

    /**
     * Busca con los criterios indicados. Si la búsqueda es inválida muestra el motivo
     * y deja en la tabla los resultados anteriores.
     */
    private void buscar() {
        try {
            resultados = contenidoController.buscar(panelContenidos.getTipo(), panelContenidos.getGenero(),
                    panelContenidos.getTitulo(), panelContenidos.getAutor());
            panelContenidos.setContenidos(resultados);
        } catch (BusquedaContenidoInvalidaException e) {
            Mensajes.error(this, e.getMessage());
        }
    }

    private void alternarMeGusta(Contenido contenido) {
        boolean marcado = meGustaController.alternar(usuario, contenido);
        panelContenidos.setContenidos(resultados); // refresca la columna "Me gusta"
        principal.actualizar();
        Mensajes.informar(this, marcado
                ? "'" + contenido.getNombre() + "' se agregó a tus me gusta."
                : "'" + contenido.getNombre() + "' ya no está en tus me gusta.");
    }

    /**
     * Atiende los botones de la ventana.
     */
    private class ManejadorAcciones implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
            Object origen = evento.getSource();
            Contenido contenido = panelContenidos.getSeleccionado();
            try {
                if (origen == btnBuscar) {
                    buscar();
                } else if (contenido == null) {
                    Mensajes.informar(VentanaBusqueda.this, "Elegí un contenido de la tabla.");
                } else if (origen == btnMeGusta) {
                    alternarMeGusta(contenido);
                } else if (origen == btnAgregar) {
                    principal.agregarAPlaylist(VentanaBusqueda.this, contenido);
                } else if (origen == btnReproducir) {
                    dispose();
                    principal.reproducir(contenido, panelContenidos.getVisibles());
                }
            } catch (DAOException | IllegalArgumentException e) {
                Mensajes.error(VentanaBusqueda.this, e.getMessage());
            }
        }
    }
}
