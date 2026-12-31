package dao.implJDBC;

import conexion.MyConnection;
import dao.ContenidoDAO;
import dao.DAOException;
import dao.Factory;
import dao.MeGustaDAO;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Contenido;

/**
 * Implementación en JDBC de {@link MeGustaDAO} sobre la tabla ME_GUSTA.
 */
public class MeGustaDAOjdbc implements MeGustaDAO {

    /**
     * {@inheritDoc}
     * @throws DAOException Si ocurre un error al escribir en la BDD.
     */
    @Override
    public void agregar(int idUsuario, int idContenido) {
        TransaccionJDBC.ejecutar(
                "INSERT OR IGNORE INTO ME_GUSTA (id_usuario, id_contenido) VALUES (?, ?)",
                new Object[] {idUsuario, idContenido},
                "UPDATE CONTENIDO SET cant_meGusta = cant_meGusta + 1 WHERE id = ?",
                idContenido, "Error al guardar el me gusta");
    }

    /**
     * {@inheritDoc}
     * @throws DAOException Si ocurre un error al escribir en la BDD.
     */
    @Override
    public void eliminar(int idUsuario, int idContenido) {
        TransaccionJDBC.ejecutar(
                "DELETE FROM ME_GUSTA WHERE id_usuario = ? AND id_contenido = ?",
                new Object[] {idUsuario, idContenido},
                "UPDATE CONTENIDO SET cant_meGusta = MAX(cant_meGusta - 1, 0) WHERE id = ?",
                idContenido, "Error al quitar el me gusta");
    }

    /**
     * {@inheritDoc}
     * @throws DAOException Si ocurre un error de lectura en la BDD.
     */
    @Override
    public boolean existe(int idUsuario, int idContenido) {
        String sql = "SELECT 1 FROM ME_GUSTA WHERE id_usuario = ? AND id_contenido = ?";
        try (PreparedStatement ps = MyConnection.getCon().prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idContenido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Error al consultar el me gusta", e);
        }
    }

    /**
     * {@inheritDoc}
     * @throws DAOException Si ocurre un error de lectura en la BDD.
     */
    @Override
    public List<Contenido> listarPorUsuario(int idUsuario) {
        String sql = "SELECT id_contenido FROM ME_GUSTA WHERE id_usuario = ? ORDER BY id_contenido";
        List<Contenido> lista = new ArrayList<>();
        try (PreparedStatement ps = MyConnection.getCon().prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                ContenidoDAO contenidoDAO = Factory.getContenidoDAO();
                while (rs.next()) {
                    lista.add(contenidoDAO.buscarPorId(rs.getInt("id_contenido")));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al listar los me gusta del usuario", e);
        }
        return lista;
    }
}
