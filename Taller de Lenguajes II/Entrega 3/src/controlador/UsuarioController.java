package controlador;

import dao.Factory;
import dao.UsuarioDAO;
import excepciones.RegistroUsuarioInvalidoException;
import java.util.List;
import modelo.UsuarioConsumidor;
import modelo.UsuarioCreador;

/**
 * Controlador que gestiona la lógica de negocio y validaciones para los usuarios.
 * Se comunica con la capa de datos a través de {@link UsuarioDAO}.
 */
public class UsuarioController {

    private static final int MIN_LONGITUD_CONTRASENA = 8;

    private UsuarioDAO usuarioDAO;

    /**
     * Constructor por defecto.
     * Inicializa la instancia del DAO de usuarios mediante la fábrica abstracta {@link Factory}.
     */
    public UsuarioController() {
        this.usuarioDAO = Factory.getUsuarioDAO();
    }

    /**
     * Registra un nuevo Usuario Consumidor en el sistema tras validar las reglas de negocio.
     *
     * @param nombre        Nombre del usuario consumidor.
     * @param apellido      Apellido del usuario consumidor.
     * @param nombreUsuario Nombre de usuario (username) único.
     * @param email         Correo electrónico único.
     * @param contrasena    Contraseña de acceso (mínimo 8 caracteres, 1 mayúscula y 1 número).
     * @throws RegistroUsuarioInvalidoException Si algún dato es inválido, la contraseña no cumple
     *                                          los requisitos o el email/username ya existen.
     */
    public void registrarConsumidor(String nombre, String apellido, String nombreUsuario,
            String email, String contrasena) throws RegistroUsuarioInvalidoException {
        validarDatosRegistro(nombre, apellido, nombreUsuario, email, contrasena);
        UsuarioConsumidor nuevoConsumidor = new UsuarioConsumidor(
                nombreUsuario.trim(), nombre.trim(), apellido.trim(), email.trim(), contrasena);
        usuarioDAO.guardar(nuevoConsumidor);
    }

    /**
     * Registra un nuevo Usuario Creador en el sistema tras validar las reglas de negocio.
     *
     * @param nombre        Nombre del usuario creador.
     * @param apellido      Apellido del usuario creador.
     * @param nombreUsuario Nombre de usuario (username) único.
     * @param email         Correo electrónico único.
     * @param contrasena    Contraseña de acceso (mínimo 8 caracteres, 1 mayúscula y 1 número).
     * @throws RegistroUsuarioInvalidoException Si algún dato es inválido, la contraseña no cumple
     *                                          los requisitos o el email/username ya existen.
     */
    public void registrarCreador(String nombre, String apellido, String nombreUsuario,
            String email, String contrasena) throws RegistroUsuarioInvalidoException {
        validarDatosRegistro(nombre, apellido, nombreUsuario, email, contrasena);
        UsuarioCreador nuevoCreador = new UsuarioCreador(
                nombreUsuario.trim(), nombre.trim(), apellido.trim(), email.trim(), contrasena);
        usuarioDAO.guardar(nuevoCreador);
    }

    /**
     * Valida las credenciales de acceso para iniciar sesión en la plataforma.
     *
     * @param nombreUsuario Nombre de usuario (username) ingresado.
     * @param contrasena    Contraseña ingresada.
     * @return El {@link UsuarioConsumidor} (o {@link UsuarioCreador}) autenticado.
     * @throws IllegalArgumentException Si los campos están vacíos o las credenciales son incorrectas.
     */
    public UsuarioConsumidor iniciarSesion(String nombreUsuario, String contrasena) {
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío.");
        }
        if (contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }

        UsuarioConsumidor usuario = usuarioDAO.buscarPorNombreUsuario(nombreUsuario.trim());
        if (usuario == null || !usuario.getContrasena().equals(contrasena)) {
            throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
        }

        return usuario;
    }

    /**
     * Busca un usuario registrado en el sistema por su identificador único.
     *
     * @param id Identificador numérico del usuario.
     * @return El {@link UsuarioConsumidor} o {@link UsuarioCreador} correspondiente, o {@code null} si no existe.
     * @throws IllegalArgumentException Si el ID ingresado es menor o igual a cero.
     */
    public UsuarioConsumidor buscarPorId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de usuario debe ser mayor a cero.");
        }
        return usuarioDAO.buscarPorId(id);
    }

    /**
     * Busca un usuario registrado en el sistema a partir de su nombre de usuario.
     *
     * @param nombreUsuario Nombre de usuario (username) a consultar.
     * @return El {@link UsuarioConsumidor} o {@link UsuarioCreador} correspondiente, o {@code null} si no se encuentra.
     * @throws IllegalArgumentException Si {@code nombreUsuario} es nulo o está en blanco.
     */
    public UsuarioConsumidor buscarPorUsername(String nombreUsuario) {
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío.");
        }
        return usuarioDAO.buscarPorNombreUsuario(nombreUsuario.trim());
    }

    /**
     * Retorna la lista completa de usuarios registrados en la plataforma.
     *
     * @return Lista de objetos {@link UsuarioConsumidor} (incluyendo creadores).
     */
    public List<UsuarioConsumidor> listarTodos() {
        return usuarioDAO.listarTodos();
    }

    /**
     * Valida todas las reglas de negocio para el registro de un nuevo usuario:
     * campos obligatorios, nombre y apellido sin dígitos, formato de email,
     * fortaleza de contraseña y unicidad de email y username en la base de datos.
     *
     * @param nombre        Nombre a validar.
     * @param apellido      Apellido a validar.
     * @param nombreUsuario Username a validar.
     * @param email         Correo electrónico a validar.
     * @param contrasena    Contraseña a validar.
     * @throws RegistroUsuarioInvalidoException Si alguna de las validaciones falla.
     */
    private void validarDatosRegistro(String nombre, String apellido, String nombreUsuario,
            String email, String contrasena) throws RegistroUsuarioInvalidoException {
        if (nombre == null || nombre.isBlank()) {
            throw new RegistroUsuarioInvalidoException("El nombre no puede estar vacío.");
        }
        if (apellido == null || apellido.isBlank()) {
            throw new RegistroUsuarioInvalidoException("El apellido no puede estar vacío.");
        }
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new RegistroUsuarioInvalidoException("El nombre de usuario no puede estar vacío.");
        }
        if (email == null || email.isBlank()) {
            throw new RegistroUsuarioInvalidoException("El correo electrónico no puede estar vacío.");
        }

        if (nombre.matches(".*\\d.*") || apellido.matches(".*\\d.*")) {
            throw new RegistroUsuarioInvalidoException(
                    "El nombre y el apellido no pueden tener dígitos numéricos.");
        }

        if (!email.contains("@") || !email.contains(".")) {
            throw new RegistroUsuarioInvalidoException(
                    "El formato del correo electrónico es inválido.");
        }

        validarContrasena(contrasena);

        if (usuarioDAO.buscarPorEmail(email.trim()) != null) {
            throw new RegistroUsuarioInvalidoException(
                    "El email '" + email + "' ya se encuentra registrado en la plataforma.");
        }

        if (usuarioDAO.buscarPorNombreUsuario(nombreUsuario.trim()) != null) {
            throw new RegistroUsuarioInvalidoException(
                    "El nombre de usuario '" + nombreUsuario + "' ya está en uso.");
        }
    }

    /**
     * Verifica que la contraseña cumpla con la longitud mínima, al menos una
     * letra mayúscula y al menos un dígito numérico.
     *
     * @param contrasena Contraseña a validar.
     * @throws RegistroUsuarioInvalidoException Si no cumple alguno de los requisitos.
     */
    private void validarContrasena(String contrasena) throws RegistroUsuarioInvalidoException {
        if (contrasena == null || contrasena.length() < MIN_LONGITUD_CONTRASENA) {
            throw new RegistroUsuarioInvalidoException(
                    "La contraseña debe tener al menos " + MIN_LONGITUD_CONTRASENA + " caracteres.");
        }
        if (!contrasena.matches(".*[A-Z].*")) {
            throw new RegistroUsuarioInvalidoException(
                    "La contraseña debe contener al menos una letra mayúscula.");
        }
        if (!contrasena.matches(".*\\d.*")) {
            throw new RegistroUsuarioInvalidoException(
                    "La contraseña debe contener al menos un número.");
        }
    }
}
