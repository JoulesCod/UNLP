package dao; 

/**
 * Indica un error al acceder a la base de datos.
 * Envuelve a {@link java.sql.SQLException} para que los controladores y las vistas no dependan de JDBC.
 */
public class DAOException extends RuntimeException { 
    
    /**
     * Crea la excepción con una descripción del error.
     * @param mensaje Descripción para mostrar al usuario.
     */
    public DAOException(String mensaje) { 
        super(mensaje); 
    } 

    /**
     * Crea la excepción conservando el error que la originó.
     * @param mensaje Descripción para mostrar al usuario.
     * @param causa Error original.
     */
    public DAOException(String mensaje, Throwable causa) { 
        super(mensaje, causa); 
    } 
}