package dao;

import java.util.List;
import modelo.Contenido;

/**
 * Interfaz de acceso a datos para los "me gusta" que los usuarios dan a los contenidos.
 */
public interface MeGustaDAO {
    /**
     * Registra el me gusta de un usuario y suma uno al contador del contenido.
     * @param idUsuario ID del usuario
     * @param idContenido ID del contenido
     */
    void agregar(int idUsuario, int idContenido);

    /**
     * Quita el me gusta de un usuario y resta uno al contador del contenido.
     * @param idUsuario ID del usuario
     * @param idContenido ID del contenido
     */
    void eliminar(int idUsuario, int idContenido);

    /**
     * Indica si el usuario ya marcó el contenido con me gusta.
     * @param idUsuario ID del usuario
     * @param idContenido ID del contenido
     * @return true si existe el me gusta
     */
    boolean existe(int idUsuario, int idContenido);

    /**
     * Devuelve los contenidos que le gustan a un usuario.
     * @param idUsuario ID del usuario
     * @return Lista de contenidos (vacía si no marcó ninguno)
     */
    List<Contenido> listarPorUsuario(int idUsuario);
}
