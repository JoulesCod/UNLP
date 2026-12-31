package excepciones;

/**
 * Excepción de negocio que se lanza cuando se intenta buscar contenidos
 * sin indicar ningún criterio (título, autor, tipo o género).
 */
public class BusquedaContenidoInvalidaException extends Exception {

    /**
     * Constructor por defecto sin mensaje de detalle.
     */
    public BusquedaContenidoInvalidaException() {
        super();
    }

    /**
     * Constructor que recibe un mensaje descriptivo del error de búsqueda.
     *
     * @param mensaje Descripción del motivo por el cual la búsqueda es inválida.
     */
    public BusquedaContenidoInvalidaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Constructor que recibe un mensaje descriptivo y la causa original.
     *
     * @param mensaje Descripción del error.
     * @param causa   Excepción original que provocó el fallo.
     */
    public BusquedaContenidoInvalidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
