package dao.implJDBC;

import dao.DAOException;
import dao.ReproduccionDAO;
import java.time.LocalDateTime;

/**
 * Implementación en JDBC de {@link ReproduccionDAO} sobre la tabla REPRODUCCION.
 */
public class ReproduccionDAOjdbc implements ReproduccionDAO {

    /**
     * {@inheritDoc}
     * @throws DAOException Si ocurre un error al escribir en la BDD.
     */
    @Override
    public void registrar(int idUsuario, int idContenido) {
        TransaccionJDBC.ejecutar(
                "INSERT INTO REPRODUCCION (fecha_hora, id_usuario, id_contenido) VALUES (?, ?, ?)",
                new Object[] {LocalDateTime.now().toString(), idUsuario, idContenido},
                "UPDATE CONTENIDO SET cant_reproducciones = cant_reproducciones + 1, "
                        + "recaudado = recaudado + 0.005 WHERE id = ?",
                idContenido, "Error al registrar la reproducción");
    }
}
