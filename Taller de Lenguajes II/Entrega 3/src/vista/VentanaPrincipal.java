package vista;

import controlador.MeGustaController;
import controlador.PlaylistController;
import controlador.PublicidadController;
import dao.DAOException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import modelo.Contenido;
import modelo.Playlist;
import modelo.UsuarioConsumidor;

/**
 * Pantalla principal: muestra las playlists y los "me gusta" del usuario, con filtros,
 * da acceso a la búsqueda y al reproductor, y emite publicidad cada cierto tiempo.
 */
public class VentanaPrincipal extends JFrame {

    private static final int DURACION_PUBLICIDAD_MS = 8_000;

    private final UsuarioConsumidor usuario;
    private final PlaylistController playlistController = new PlaylistController();
    private final MeGustaController meGustaController = new MeGustaController();
    private final PublicidadController publicidadController = new PublicidadController();

    private final DefaultListModel<String> modeloListas = new DefaultListModel<>();
    private final JList<String> lstListas = new JList<>(modeloListas);
    private final PanelContenidos panelContenidos = new PanelContenidos(true);
    private final JLabel lblPublicidad = new JLabel(" ", SwingConstants.CENTER);
    private final Timer ocultarPublicidad;

    private final JButton btnBuscar = new JButton("Buscar contenidos");
    private final JButton btnCerrarSesion = new JButton("Cerrar sesión");
    private final JButton btnNuevaPlaylist = new JButton("Nueva playlist");
    private final JButton btnEliminarPlaylist = new JButton("Eliminar playlist");
    private final JButton btnReproducir = new JButton("Reproducir");
    private final JButton btnQuitar = new JButton("Quitar de la lista");

    private List<Playlist> playlists = new ArrayList<>();
    private VentanaReproductor reproductor;

    /**
     * Construye la pantalla principal para un usuario que ya inició sesión.
     *
     * @param usuario Usuario autenticado.
     */
    public VentanaPrincipal(UsuarioConsumidor usuario) {
        super("Streaming de audio");
        this.usuario = usuario;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        add(crearEncabezado(), BorderLayout.NORTH);
        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, crearPanelListas(), crearPanelContenidos());
        division.setDividerLocation(210);
        add(division, BorderLayout.CENTER);
        add(crearPublicidad(), BorderLayout.SOUTH);

        ocultarPublicidad = new Timer(DURACION_PUBLICIDAD_MS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                lblPublicidad.setVisible(false);
            }
        });
        ocultarPublicidad.setRepeats(false);

        registrarManejadores();
        actualizar();
        iniciarPublicidad();

        setSize(1080, 600);
        setLocationRelativeTo(null);
    }

    private JPanel crearEncabezado() {
        JLabel lblSaludo = new JLabel("Hola, " + usuario.getNombre());
        Estilo.titulo(lblSaludo);
        Estilo.botonPrincipal(btnBuscar);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnBuscar);
        botones.add(btnCerrarSesion);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(Estilo.margen(10, 14));
        panel.add(lblSaludo, BorderLayout.WEST);
        panel.add(botones, BorderLayout.EAST);
        return panel;
    }

    private JPanel crearPanelListas() {
        lstListas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstListas.setFixedCellHeight(34);

        JPanel botones = new JPanel(new GridLayout(2, 1, 0, 6));
        botones.setBackground(Estilo.PANEL);
        botones.add(btnNuevaPlaylist);
        botones.add(btnEliminarPlaylist);

        JLabel lblListas = new JLabel("Tus listas");
        Estilo.secundario(lblListas);
        JScrollPane desplazamiento = new JScrollPane(lstListas);
        desplazamiento.setBorder(null);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Estilo.PANEL);
        panel.setBorder(Estilo.margen(12, 12));
        panel.add(lblListas, BorderLayout.NORTH);
        panel.add(desplazamiento, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelContenidos() {
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setBorder(Estilo.margen(4, 8));
        botones.add(btnQuitar);
        botones.add(btnReproducir);
        btnReproducir.setIcon(Icono.REPRODUCIR);
        Estilo.botonPrincipal(btnReproducir);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(panelContenidos, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel crearPublicidad() {
        lblPublicidad.setOpaque(true);
        lblPublicidad.setBackground(Estilo.PUBLICIDAD);
        lblPublicidad.setForeground(Estilo.SOBRE_PUBLICIDAD);
        lblPublicidad.setBorder(Estilo.margen(12, 12));
        lblPublicidad.setVisible(false);
        return lblPublicidad;
    }

    private void registrarManejadores() {
        ManejadorAcciones manejador = new ManejadorAcciones();
        JButton[] botones = {btnBuscar, btnCerrarSesion, btnNuevaPlaylist,
            btnEliminarPlaylist, btnReproducir, btnQuitar};
        for (JButton boton : botones) {
            boton.addActionListener(manejador);
        }

        panelContenidos.vincularDobleClic(btnReproducir);

        lstListas.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent evento) {
                if (!evento.getValueIsAdjusting()) {
                    mostrarListaElegida();
                }
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent evento) {
                publicidadController.detener();
                ocultarPublicidad.stop();
            }
        });
    }

    /**
     * Vuelve a leer las listas del usuario y conserva la que estaba elegida.
     * Lo llaman también las otras ventanas cuando cambian algún dato.
     */
    void actualizar() {
        int elegida = Math.max(lstListas.getSelectedIndex(), 0);
        playlists = playlistController.obtenerPorUsuario(usuario.getId());
        modeloListas.clear();
        modeloListas.addElement("Me gusta");
        for (Playlist p : playlists) {
            modeloListas.addElement(p.getNombre());
        }
        lstListas.setSelectedIndex(Math.min(elegida, playlists.size()));
    }

    /**
     * Devuelve la playlist elegida.
     *
     * @return La playlist, o {@code null} si está elegida la lista "Me gusta".
     */
    private Playlist getPlaylistElegida() {
        int indice = lstListas.getSelectedIndex();
        return indice > 0 ? playlists.get(indice - 1) : null;
    }

    private void mostrarListaElegida() {
        if (lstListas.isSelectionEmpty()) {
            return;
        }
        Playlist playlist = getPlaylistElegida();
        panelContenidos.setMensajeVacio(playlist == null
                ? "Todavía no tenés me gusta. Buscá contenidos para empezar."
                : "Esta playlist está vacía. Agregale contenidos desde la búsqueda.");
        try {
            panelContenidos.setContenidos(playlist == null
                    ? meGustaController.listar(usuario)
                    : playlistController.obtenerContenidosDePlaylist(playlist.getId()));
        } catch (DAOException e) {
            Mensajes.error(this, e.getMessage());
        }
    }

    /**
     * Reproduce un contenido. Si el reproductor ya estaba abierto, lo reemplaza por el nuevo.
     *
     * @param contenido Contenido a reproducir, o {@code null} si no se eligió ninguno.
     * @param lista     Lista de la que forma parte, para pasar al anterior o al siguiente.
     */
    void reproducir(Contenido contenido, List<Contenido> lista) {
        if (contenido == null) {
            Mensajes.informar(this, "Elegí un contenido de la tabla.");
            return;
        }
        if (reproductor == null || !reproductor.isDisplayable()) {
            reproductor = new VentanaReproductor(this, usuario);
            reproductor.setVisible(true);
        }
        reproductor.reproducir(lista, lista.indexOf(contenido));
        reproductor.toFront();
    }

    private void crearPlaylist() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la playlist:",
                "Nueva playlist", JOptionPane.PLAIN_MESSAGE);
        if (nombre == null) {
            return; // el usuario canceló
        }
        playlistController.crearPlaylist(nombre, usuario.getId());
        actualizar();
        lstListas.setSelectedIndex(playlists.size());
    }

    /**
     * Pregunta en cuál de las playlists del usuario guardar un contenido y lo agrega.
     * La usan la búsqueda y el reproductor.
     *
     * @param ventana   Ventana sobre la que aparecen los avisos.
     * @param contenido Contenido a agregar.
     * @throws IllegalArgumentException Si el contenido ya está en la playlist elegida.
     */
    void agregarAPlaylist(Component ventana, Contenido contenido) {
        List<Playlist> opciones = playlistController.obtenerPorUsuario(usuario.getId());
        if (opciones.isEmpty()) {
            Mensajes.informar(ventana, "Todavía no tenés playlists. Creá una desde la pantalla principal.");
            return;
        }
        String[] nombres = new String[opciones.size()];
        for (int i = 0; i < nombres.length; i++) {
            nombres[i] = opciones.get(i).getNombre();
        }
        Object elegido = JOptionPane.showInputDialog(ventana, "Playlist:", "Agregar a playlist",
                JOptionPane.PLAIN_MESSAGE, null, nombres, nombres[0]);
        if (elegido == null) {
            return; // el usuario canceló
        }
        for (Playlist playlist : opciones) {
            if (playlist.getNombre().equals(elegido)) {
                playlistController.agregarContenido(playlist.getId(), contenido.getId());
                actualizar();
                Mensajes.informar(ventana, "Se agregó a '" + playlist.getNombre() + "'.");
                return;
            }
        }
    }

    private void eliminarPlaylist() {
        Playlist playlist = getPlaylistElegida();
        if (playlist == null) {
            Mensajes.informar(this, "Elegí primero una de tus playlists. La lista \"Me gusta\" no se puede eliminar.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar la playlist '" + playlist.getNombre() + "'?",
                "Eliminar playlist", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            playlistController.eliminar(playlist.getId());
            actualizar();
        }
    }

    private void quitarDeLaLista() {
        Contenido contenido = panelContenidos.getSeleccionado();
        if (contenido == null) {
            Mensajes.informar(this, "Elegí un contenido de la tabla.");
            return;
        }
        Playlist playlist = getPlaylistElegida();
        if (playlist == null) {
            meGustaController.alternar(usuario, contenido);
        } else {
            playlistController.quitarContenido(playlist.getId(), contenido.getId());
        }
        mostrarListaElegida();
    }

    private void cerrarSesion() {
        dispose(); // también cierra la búsqueda y el reproductor, que dependen de esta ventana
        new VentanaLoginRegistro().setVisible(true);
    }

    /**
     * Pide las publicidades al controlador. El aviso llega desde el hilo del temporizador
     * y se muestra con {@code invokeLater}, porque Swing solo se modifica desde su propio hilo.
     */
    private void iniciarPublicidad() {
        publicidadController.iniciar(usuario, new Consumer<String>() {
            @Override
            public void accept(String texto) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        lblPublicidad.setText("Publicidad: " + texto);
                        lblPublicidad.setVisible(true);
                        ocultarPublicidad.restart();
                    }
                });
            }
        });
    }

    /**
     * Atiende los botones de la ventana.
     */
    private class ManejadorAcciones implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
            Object origen = evento.getSource();
            try {
                if (origen == btnBuscar) {
                    new VentanaBusqueda(VentanaPrincipal.this, usuario).setVisible(true);
                } else if (origen == btnReproducir) {
                    reproducir(panelContenidos.getSeleccionado(), panelContenidos.getVisibles());
                } else if (origen == btnQuitar) {
                    quitarDeLaLista();
                } else if (origen == btnNuevaPlaylist) {
                    crearPlaylist();
                } else if (origen == btnEliminarPlaylist) {
                    eliminarPlaylist();
                } else if (origen == btnCerrarSesion) {
                    cerrarSesion();
                }
            } catch (DAOException | IllegalArgumentException e) {
                Mensajes.error(VentanaPrincipal.this, e.getMessage());
            }
        }
    }
}
