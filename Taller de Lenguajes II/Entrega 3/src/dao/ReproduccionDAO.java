package dao;

/**
 * Interfaz de acceso a datos para el historial de reproducciones.
 */
public interface ReproduccionDAO {
    /**
     * Guarda una reproducción en el historial del usuario y actualiza
     * el contador de reproducciones y lo recaudado por el contenido.
     * @param idUsuario ID del usuario que escucha
     * @param idContenido ID del contenido escuchado
     */
    void registrar(int idUsuario, int idContenido);
}
