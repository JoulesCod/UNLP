package controlador;

import dao.Factory;
import dao.MeGustaDAO;
import java.util.List;
import modelo.Contenido;
import modelo.UsuarioConsumidor;

/**
 * Controlador que gestiona los "me gusta" de los usuarios.
 */
public class MeGustaController {

    private MeGustaDAO meGustaDAO;

    /**
     * Constructor que inicializa el DAO a través de la fábrica Factory
     */
    public MeGustaController() {
        this.meGustaDAO = Factory.getMeGustaDAO();
    }

    /**
     * Marca el contenido con me gusta o, si ya estaba marcado, lo desmarca.
     *
     * @param usuario Usuario que realiza la acción
     * @param contenido Contenido a marcar o desmarcar
     * @return {@code true} si quedó marcado, {@code false} si quedó desmarcado
     */
    public boolean alternar(UsuarioConsumidor usuario, Contenido contenido) {
        if (tieneMeGusta(usuario, contenido)) {
            meGustaDAO.eliminar(usuario.getId(), contenido.getId());
            contenido.decrementarMeGusta();
            return false;
        }
        meGustaDAO.agregar(usuario.getId(), contenido.getId());
        contenido.incrementarMeGusta();
        return true;
    }

    /**
     * Indica si el usuario marcó el contenido con me gusta.
     *
     * @param usuario Usuario a consultar
     * @param contenido Contenido a consultar
     * @return {@code true} si está marcado
     */
    public boolean tieneMeGusta(UsuarioConsumidor usuario, Contenido contenido) {
        return meGustaDAO.existe(usuario.getId(), contenido.getId());
    }

    /**
     * Devuelve los contenidos que le gustan al usuario.
     *
     * @param usuario Usuario a consultar
     * @return Lista de contenidos con me gusta
     */
    public List<Contenido> listar(UsuarioConsumidor usuario) {
        return meGustaDAO.listarPorUsuario(usuario.getId());
    }
}
