package modelo;

/**
 * Representa los géneros musicales y temáticos disponibles en la plataforma de streaming.
 * Define un conjunto fijo de constantes para clasificar el {@link Contenido}.
 */
public enum Genero {
    /** Rock. */
    ROCK("Rock"),
    /** Pop. */
    POP("Pop"),
    /** Trap. */
    TRAP("Trap"),
    /** Hip hop. */
    HIP_HOP("Hip hop"),
    /** Clásicos. */
    CLASICOS("Clásicos"),
    /** Historia. */
    HISTORIA("Historia"),
    /** Ciencia. */
    CIENCIA("Ciencia"),
    /** Entretenimiento. */
    ENTRETENIMIENTO("Entretenimiento"),
    /** Terror. */
    TERROR("Terror"),
    /** Policial. */
    POLICIAL("Policial"),
    /** Poético. */
    POETICO("Poético");

    private final String nombre;

    Genero(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve el género como se le muestra al usuario. En la base de datos se guarda {@link #name()}.
     * @return Nombre legible, por ejemplo "Hip hop".
     */
    @Override
    public String toString() {
        return this.nombre;
    }
}
