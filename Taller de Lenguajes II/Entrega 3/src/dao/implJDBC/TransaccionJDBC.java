package dao.implJDBC;

import conexion.MyConnection;
import dao.DAOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Ejecuta varias sentencias SQL como una única transacción: se guardan todas o ninguna.
 * Solo la usan los DAOs de este paquete.
 */
class TransaccionJDBC {

    private TransaccionJDBC() { }

    /**
     * Ejecuta la primera sentencia y, solo si modificó alguna fila, la segunda.
     *
     * @param sqlPrincipal    INSERT o DELETE con parámetros.
     * @param datos           Valores de la sentencia principal, en orden.
     * @param sqlContador     UPDATE sobre CONTENIDO cuyo único parámetro es el id.
     * @param idContenido     ID del contenido a actualizar.
     * @param mensajeError    Mensaje de la excepción si algo falla.
     * @throws DAOException Si falla alguna sentencia. En ese caso no se guarda ningún cambio.
     */
    static void ejecutar(String sqlPrincipal, Object[] datos, String sqlContador,
            int idContenido, String mensajeError) {
        Connection con = MyConnection.getCon();
        try {
            con.setAutoCommit(false);
            try (PreparedStatement principal = con.prepareStatement(sqlPrincipal);
                 PreparedStatement contador = con.prepareStatement(sqlContador)) {
                for (int i = 0; i < datos.length; i++) {
                    principal.setObject(i + 1, datos[i]);
                }
                if (principal.executeUpdate() > 0) {
                    contador.setInt(1, idContenido);
                    contador.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DAOException(mensajeError, e);
        }
    }
}
