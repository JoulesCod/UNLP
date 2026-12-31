package excepciones;

/**
 * Excepción de negocio que se lanza cuando los datos ingresados para registrar
 * un nuevo usuario no cumplen con las reglas de validación de la plataforma
 * (campos inválidos, contraseña insegura o usuario/email duplicados).
 */
public class RegistroUsuarioInvalidoException extends Exception {

    /**
     * Constructor por defecto sin mensaje de detalle.
     */
    public RegistroUsuarioInvalidoException() {
        super();
    }

    /**
     * Constructor que recibe un mensaje descriptivo del error de validación.
     *
     * @param mensaje Descripción del motivo por el cual el registro es inválido.
     */
    public RegistroUsuarioInvalidoException(String mensaje) {
        super(mensaje);
    }

    /**
     * Constructor que recibe un mensaje descriptivo y la causa original.
     *
     * @param mensaje Descripción del error.
     * @param causa   Excepción original que provocó el fallo.
     */
    public RegistroUsuarioInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
