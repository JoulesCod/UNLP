package vista;

import controlador.UsuarioController;
import dao.DAOException;
import excepciones.RegistroUsuarioInvalidoException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import modelo.UsuarioConsumidor;

/**
 * Pantalla de inicio de sesión y registro de usuarios.
 * Muestra uno de los dos formularios por vez mediante un {@link CardLayout}.
 */
public class VentanaLoginRegistro extends JFrame {

    private static final String LOGIN = "login";
    private static final String REGISTRO = "registro";
    private static final String CONSUMIDOR = "Consumidor";
    private static final String CREADOR = "Creador";

    private final UsuarioController usuarioController = new UsuarioController();

    private final CardLayout cartas = new CardLayout();
    private final JPanel panelCartas = new JPanel(cartas);

    private final JTextField txtUsuarioLogin = new JTextField(18);
    private final JPasswordField txtContrasenaLogin = new JPasswordField(18);
    private final JButton btnIngresar = new JButton("Iniciar sesión");
    private final JButton btnIrARegistro = new JButton("Crear una cuenta");

    private final JTextField txtNombre = new JTextField(18);
    private final JTextField txtApellido = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtContrasena = new JPasswordField(18);
    private final JLabel lblRequisitos =
            new JLabel("<html>Mínimo 8 caracteres, con una<br>mayúscula y un número</html>");
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[] {CONSUMIDOR, CREADOR});
    private final JButton btnRegistrar = new JButton("Registrarme");
    private final JButton btnVolver = new JButton("Volver");

    /**
     * Construye la ventana y muestra el formulario de inicio de sesión.
     */
    public VentanaLoginRegistro() {
        super("Streaming de audio");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Estilo.secundario(lblRequisitos);
        panelCartas.add(crearFormulario("Iniciar sesión",
                new String[] {"Usuario", "Contraseña"},
                new JComponent[] {txtUsuarioLogin, txtContrasenaLogin},
                btnIrARegistro, btnIngresar), LOGIN);
        panelCartas.add(crearFormulario("Crear una cuenta",
                new String[] {"Nombre", "Apellido", "Email", "Usuario", "Contraseña", "", "Tipo de cuenta"},
                new JComponent[] {txtNombre, txtApellido, txtEmail, txtUsuario, txtContrasena, lblRequisitos, cmbTipo},
                btnVolver, btnRegistrar), REGISTRO);
        add(panelCartas);

        ManejadorAcciones manejador = new ManejadorAcciones();
        btnIngresar.addActionListener(manejador);
        txtContrasenaLogin.addActionListener(manejador); // Enter en la contraseña también ingresa
        btnIrARegistro.addActionListener(manejador);
        btnRegistrar.addActionListener(manejador);
        btnVolver.addActionListener(manejador);

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Arma un formulario con título, una fila por campo y los botones al pie.
     */
    private JPanel crearFormulario(String titulo, String[] etiquetas, JComponent[] campos,
            JButton secundario, JButton principal) {
        JLabel lblTitulo = new JLabel(titulo);
        Estilo.titulo(lblTitulo);
        Estilo.botonPrincipal(principal);

        JPanel grilla = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        for (int fila = 0; fila < campos.length; fila++) {
            JLabel etiqueta = new JLabel(etiquetas[fila]);
            Estilo.secundario(etiqueta);
            etiqueta.setLabelFor(campos[fila]);
            gbc.gridy = fila;
            gbc.gridx = 0;
            grilla.add(etiqueta, gbc);
            gbc.gridx = 1;
            grilla.add(campos[fila], gbc);
        }

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(secundario);
        botones.add(principal);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(Estilo.margen(24, 32));
        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(grilla, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Valida las credenciales y, si son correctas, abre la pantalla principal.
     */
    private void iniciarSesion() {
        try {
            UsuarioConsumidor usuario = usuarioController.iniciarSesion(
                    txtUsuarioLogin.getText(), new String(txtContrasenaLogin.getPassword()));
            new VentanaPrincipal(usuario).setVisible(true);
            dispose();
        } catch (IllegalArgumentException e) {
            Mensajes.error(this, e.getMessage());
            txtContrasenaLogin.setText("");
        }
    }

    /**
     * Registra la cuenta y vuelve al inicio de sesión con el usuario ya escrito.
     */
    private void registrar() {
        String contrasena = new String(txtContrasena.getPassword());
        try {
            if (CREADOR.equals(cmbTipo.getSelectedItem())) {
                usuarioController.registrarCreador(txtNombre.getText(), txtApellido.getText(),
                        txtUsuario.getText(), txtEmail.getText(), contrasena);
            } else {
                usuarioController.registrarConsumidor(txtNombre.getText(), txtApellido.getText(),
                        txtUsuario.getText(), txtEmail.getText(), contrasena);
            }
            Mensajes.informar(this, "La cuenta se creó. Ya podés iniciar sesión.");
            txtUsuarioLogin.setText(txtUsuario.getText().trim());
            txtContrasena.setText("");
            cartas.show(panelCartas, LOGIN);
        } catch (RegistroUsuarioInvalidoException e) {
            Mensajes.error(this, e.getMessage());
        }
    }

    /**
     * Atiende los botones de los dos formularios.
     */
    private class ManejadorAcciones implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
            Object origen = evento.getSource();
            try {
                if (origen == btnIngresar || origen == txtContrasenaLogin) {
                    iniciarSesion();
                } else if (origen == btnRegistrar) {
                    registrar();
                } else if (origen == btnIrARegistro) {
                    cartas.show(panelCartas, REGISTRO);
                } else if (origen == btnVolver) {
                    cartas.show(panelCartas, LOGIN);
                }
            } catch (DAOException e) {
                Mensajes.error(VentanaLoginRegistro.this, e.getMessage());
            }
        }
    }
}
