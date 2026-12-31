package vista;

import controlador.MeGustaController;
import controlador.ReproduccionController;
import dao.DAOException;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSlider;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import modelo.Contenido;
import modelo.UsuarioConsumidor;
import util.ReproductorAudio;

/**
 * Pantalla del reproductor: reproduce el audio de una lista de contenidos, con controles
 * de pausa, posición y volumen. Al terminar un contenido pasa al siguiente de la lista.
 */
public class VentanaReproductor extends JDialog {

    private static final int SALTO_SEGUNDOS = 10;
    private static final int REFRESCO_MS = 250;
    private static final int LADO_PORTADA = 84;

    private final VentanaPrincipal principal;
    private final UsuarioConsumidor usuario;
    private final ReproduccionController reproduccionController = new ReproduccionController();
    private final MeGustaController meGustaController = new MeGustaController();

    private final JLabel lblPortada = new JLabel();
    private final JLabel lblTitulo = new JLabel();
    private final JLabel lblDetalle = new JLabel();
    private final JLabel lblEstado = new JLabel();
    private final JProgressBar barra = new JProgressBar();
    private final JLabel lblPosicion = new JLabel("00:00");
    private final JLabel lblDuracion = new JLabel("00:00");
    private final JButton btnAnterior = new JButton(Icono.ANTERIOR);
    private final JButton btnRetroceder = new JButton("-" + SALTO_SEGUNDOS + " s");
    private final JButton btnReproducir = new JButton("Reproducir");
    private final JButton btnDetener = new JButton("Detener");
    private final JButton btnAdelantar = new JButton("+" + SALTO_SEGUNDOS + " s");
    private final JButton btnSiguiente = new JButton(Icono.SIGUIENTE);
    private final JButton btnMeGusta = new JButton();
    private final JButton btnAgregar = new JButton("Agregar a playlist");
    private final JSlider sldVolumen = new JSlider(0, 100, 100);
    private final Timer refresco;

    private List<Contenido> lista;
    private int indice;
    private Contenido contenido;
    private ReproductorAudio audio; // null mientras se carga
    private SwingWorker<ReproductorAudio, Void> carga; // última carga pedida, null si se cerró la ventana

    /**
     * Construye el reproductor, que empieza a sonar al llamar a {@link #reproducir(List, int)}.
     *
     * @param principal Ventana principal, a la que se avisa cuando cambian los contadores.
     * @param usuario   Usuario que escucha.
     */
    public VentanaReproductor(VentanaPrincipal principal, UsuarioConsumidor usuario) {
        super(principal, "Reproductor", false);
        this.principal = principal;
        this.usuario = usuario;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        add(crearDatos(), BorderLayout.NORTH);
        add(crearProgreso(), BorderLayout.CENTER);
        add(crearControles(), BorderLayout.SOUTH);
        habilitarControles(false);

        refresco = new Timer(REFRESCO_MS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                mostrarProgreso();
                if (audio.haTerminado() && !audio.estaReproduciendo() && haySiguiente()) {
                    reproducir(lista, indice + 1);
                }
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent evento) {
                carga = null;
                liberarAudio();
            }
        });

        setSize(680, 340);
        setLocationRelativeTo(principal);
    }

    /**
     * Reproduce un contenido de una lista. Si había otro sonando, lo reemplaza.
     *
     * @param lista  Lista que se recorre con los botones de anterior y siguiente.
     * @param indice Posición del contenido a reproducir.
     */
    void reproducir(List<Contenido> lista, int indice) {
        liberarAudio();
        this.lista = lista;
        this.indice = indice;
        this.contenido = lista.get(indice);

        lblPortada.setIcon(new Portada(contenido, LADO_PORTADA));
        lblTitulo.setText(contenido.getNombre());
        lblDetalle.setText(contenido.getArtista().getNombreUsuario() + "  |  "
                + contenido.getTipo() + "  |  " + contenido.getGenero());
        lblEstado.setText("Cargando audio...");
        barra.setValue(0);
        lblPosicion.setText(PanelContenidos.formatearTiempo(0));
        lblDuracion.setText(PanelContenidos.formatearTiempo(contenido.getDuracionEnSegundos()));
        btnAnterior.setEnabled(indice > 0);
        btnSiguiente.setEnabled(haySiguiente());
        habilitarControles(false);
        cargarAudio();
        try {
            actualizarMeGusta(meGustaController.tieneMeGusta(usuario, contenido));
        } catch (DAOException e) {
            Mensajes.error(this, e.getMessage());
        }
    }

    private boolean haySiguiente() {
        return indice + 1 < lista.size();
    }

    /**
     * Detiene el audio actual, si hay uno, y libera la salida de sonido.
     */
    private void liberarAudio() {
        refresco.stop();
        if (audio != null) {
            audio.cerrar();
            audio = null;
        }
    }

    private JPanel crearDatos() {
        Estilo.titulo(lblTitulo);
        Estilo.secundario(lblDetalle);
        Estilo.secundario(lblEstado);

        JPanel textos = new JPanel(new GridLayout(3, 1, 0, 4));
        textos.add(lblTitulo);
        textos.add(lblDetalle);
        textos.add(lblEstado);

        btnMeGusta.setIcon(Icono.ME_GUSTA);
        JPanel acciones = new JPanel(new GridLayout(2, 1, 0, 6));
        acciones.add(btnMeGusta);
        acciones.add(btnAgregar);
        JPanel esquina = new JPanel(new BorderLayout()); // evita que los botones ocupen todo el alto
        esquina.add(acciones, BorderLayout.NORTH);

        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBorder(Estilo.margen(18, 22));
        panel.add(lblPortada, BorderLayout.WEST);
        panel.add(textos, BorderLayout.CENTER);
        panel.add(esquina, BorderLayout.EAST);
        return panel;
    }

    private JPanel crearProgreso() {
        barra.setPreferredSize(new Dimension(0, 10));
        barra.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        barra.setToolTipText("Hacé clic para ir a esa parte");
        barra.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent evento) {
                if (audio != null) {
                    audio.irA(audio.getDuracion() * evento.getX() / barra.getWidth());
                    mostrarProgreso();
                }
            }
        });
        Estilo.secundario(lblPosicion);
        Estilo.secundario(lblDuracion);

        JPanel tiempos = new JPanel(new BorderLayout());
        tiempos.add(lblPosicion, BorderLayout.WEST);
        tiempos.add(lblDuracion, BorderLayout.EAST);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(Estilo.margen(0, 22));
        panel.add(barra, BorderLayout.NORTH);
        panel.add(tiempos, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearControles() {
        btnReproducir.setIcon(Icono.REPRODUCIR);
        btnDetener.setIcon(Icono.DETENER);
        Estilo.botonPrincipal(btnReproducir);

        Dimension medida = new Dimension(42, btnDetener.getPreferredSize().height);
        btnAnterior.setPreferredSize(medida);
        btnSiguiente.setPreferredSize(medida);
        btnAnterior.setToolTipText("Anterior");
        btnSiguiente.setToolTipText("Siguiente");

        JPanel panel = new JPanel(new FlowLayout());
        ManejadorAcciones manejador = new ManejadorAcciones();
        JButton[] botones = {btnAnterior, btnRetroceder, btnReproducir,
            btnDetener, btnAdelantar, btnSiguiente};
        for (JButton boton : botones) {
            boton.addActionListener(manejador);
            panel.add(boton);
        }
        btnMeGusta.addActionListener(manejador); // estos dos están junto al título, no entre los controles
        btnAgregar.addActionListener(manejador);

        JPanel sector = new JPanel(new BorderLayout());
        sector.setBorder(Estilo.margen(8, 10));
        sector.add(panel, BorderLayout.CENTER);
        sector.add(crearVolumen(), BorderLayout.SOUTH);
        return sector;
    }

    private JPanel crearVolumen() {
        JLabel lblVolumen = new JLabel("Volumen", Icono.VOLUMEN, JLabel.LEFT);
        lblVolumen.setLabelFor(sldVolumen);
        Estilo.secundario(lblVolumen);
        sldVolumen.setPreferredSize(new Dimension(160, 24));
        sldVolumen.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent evento) {
                if (audio != null) {
                    audio.setVolumen(sldVolumen.getValue());
                }
            }
        });

        JPanel panel = new JPanel(new FlowLayout());
        panel.add(lblVolumen);
        panel.add(sldVolumen);
        return panel;
    }

    private void habilitarControles(boolean habilitados) {
        btnRetroceder.setEnabled(habilitados);
        btnReproducir.setEnabled(habilitados);
        btnDetener.setEnabled(habilitados);
        btnAdelantar.setEnabled(habilitados);
    }

    /**
     * Lee el archivo en un hilo secundario para no congelar la ventana.
     * {@code done()} vuelve a ejecutarse en el hilo de Swing. Si mientras tanto se eligió otro
     * contenido o se cerró la ventana, el audio que llega tarde se descarta.
     */
    private void cargarAudio() {
        Contenido pedido = contenido;
        carga = new SwingWorker<ReproductorAudio, Void>() {
            @Override
            protected ReproductorAudio doInBackground() throws Exception {
                return reproduccionController.cargarAudio(pedido);
            }

            @Override
            protected void done() {
                boolean vigente = carga == this;
                try {
                    ReproductorAudio cargado = get();
                    if (vigente) {
                        audioCargado(cargado);
                    } else {
                        cargado.cerrar();
                    }
                } catch (ExecutionException e) {
                    // La causa es la excepción que lanzó el controlador, con el motivo para el usuario
                    if (vigente) {
                        lblEstado.setText("No se puede reproducir.");
                        Mensajes.error(VentanaReproductor.this, e.getCause().getMessage());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (DAOException e) {
                    Mensajes.error(VentanaReproductor.this, e.getMessage());
                }
            }
        };
        carga.execute();
    }

    /**
     * Empieza a reproducir el audio recién cargado y registra la reproducción.
     */
    private void audioCargado(ReproductorAudio cargado) {
        audio = cargado;
        audio.setVolumen(sldVolumen.getValue());
        lblEstado.setText(contenido.reproducirContenido());
        barra.setMaximum((int) (audio.getDuracion() * 1000));
        habilitarControles(true);
        audio.reproducir();
        refresco.start();
        reproduccionController.registrarReproduccion(usuario, contenido);
        principal.actualizar();
    }

    private void mostrarProgreso() {
        barra.setValue((int) (audio.getPosicion() * 1000));
        lblPosicion.setText(PanelContenidos.formatearTiempo((int) audio.getPosicion()));
        lblDuracion.setText(PanelContenidos.formatearTiempo((int) audio.getDuracion()));
        btnReproducir.setText(audio.estaReproduciendo() ? "Pausar" : "Reproducir");
        btnReproducir.setIcon(audio.estaReproduciendo() ? Icono.PAUSAR : Icono.REPRODUCIR);
    }

    private void actualizarMeGusta(boolean marcado) {
        btnMeGusta.setText(marcado ? "Ya no me gusta" : "Me gusta");
    }

    /**
     * Atiende los controles del reproductor.
     */
    private class ManejadorAcciones implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
            Object origen = evento.getSource();
            if (origen == btnMeGusta) {
                try {
                    actualizarMeGusta(meGustaController.alternar(usuario, contenido));
                    principal.actualizar();
                } catch (DAOException e) {
                    Mensajes.error(VentanaReproductor.this, e.getMessage());
                }
                return;
            }
            if (origen == btnAgregar) {
                try {
                    principal.agregarAPlaylist(VentanaReproductor.this, contenido);
                } catch (DAOException | IllegalArgumentException e) {
                    Mensajes.error(VentanaReproductor.this, e.getMessage());
                }
                return;
            }
            if (origen == btnAnterior || origen == btnSiguiente) {
                reproducir(lista, origen == btnAnterior ? indice - 1 : indice + 1);
                return;
            }
            if (origen == btnReproducir) {
                if (audio.estaReproduciendo()) {
                    audio.pausar();
                } else {
                    audio.reproducir();
                }
            } else if (origen == btnDetener) {
                audio.detener();
            } else if (origen == btnRetroceder) {
                audio.irA(audio.getPosicion() - SALTO_SEGUNDOS);
            } else if (origen == btnAdelantar) {
                audio.irA(audio.getPosicion() + SALTO_SEGUNDOS);
            }
            mostrarProgreso();
        }
    }
}
