package modelo;

/**
 * Representa una canción dentro de la plataforma de streaming. 
 * Hereda de {@link Contenido} y añade información sobre la letra, artista invitado y si es un single.
 */
public class Cancion extends Contenido{
    private String letra;
    private String invitado; 
    private boolean esSingle;

    /**
     * Constructor completo para una canción con artista invitado.
     * @param nombre Título de la canción. 
     * @param duracionEnSegundos Duración total en segundos.
     * @param genero {@link Genero Género} musical.
     * @param creador {@link UsuarioCreador} autor de la obra.
     * @param letra Letra completa de la canción. 
     * @param invitado Nombre del artista invitado / feat (puede ser {@code null}). 
     * @param esSingle {@code true} si se lanzó como sencillo individual, {@code false} en caso contrario
     */
    public Cancion(String nombre, int duracionEnSegundos, Genero genero, 
    UsuarioCreador creador, String letra, String invitado, boolean esSingle){
        super(nombre, duracionEnSegundos, genero, creador);
        this.letra= letra;
        this.invitado= invitado;
        this.esSingle= esSingle;
    }

    /**
     * Constructor sobrecargado para una canción sin artista invitado. 
     * @param nombre Título de la canción.
     * @param duracionEnSegundos Duración total en segundos.
     * @param genero {@link Genero Género} musical.  
     * @param creador {@link UsuarioCreador} autor de la obra.
     * @param letra Letra de la canción.
     * @param esSingle {@code true} si es un sencillo individual.
     */
    public Cancion(String nombre, int duracionEnSegundos, Genero genero, 
    UsuarioCreador creador, String letra, boolean esSingle){
        this(nombre, duracionEnSegundos, genero, creador, letra, null, esSingle);
    }

    /**
     * Describe la reproducción de la canción con sus datos propios.
     * @return Texto a mostrar por la vista.
     */
    @Override
    public String reproducirContenido(){
        String textoInvitado = (invitado != null && !invitado.isBlank()) ? " (feat. " + getInvitado() + ")" : ""; 
        return "Reproduciendo la canción: " + getNombre() + textoInvitado;
    }

    @Override
    public String getTipo(){
        return "Canción";
    }

    // --- getters ---
    /**
     * Devuelve la letra de la canción.
     * @return Letra de la canción.
     */
    public String getLetra() { 
        return this.letra; 
    } 
    /**
     * Modifica la letra de la canción. Ignora los textos nulos o vacíos.
     * @param letra Letra de la canción.
     */
    public void setLetra(String letra) { 
        if (letra != null && !letra.isBlank()) { 
            this.letra = letra; 
        } 
    } 
    /**
     * Devuelve el nombre del artista invitado.
     * @return Nombre del artista invitado, o {@code null} si no tiene.
     */
    public String getInvitado() { 
        return this.invitado; 
    } 
    /**
     * Modifica el nombre del artista invitado. Admite {@code null} si no tiene.
     * @param invitado Nombre del artista invitado.
     */
    public void setInvitado(String invitado) { 
        this.invitado = invitado; 
    } 
    /**
     * Indica si la canción se lanzó como sencillo.
     * @return {@code true} si es un sencillo.
     */
    public boolean isEsSingle() {
        return this.esSingle; 
    } 
    /**
     * Indica si la canción se lanzó como sencillo. Equivale a {@link #isEsSingle()}.
     * @return {@code true} si es un sencillo.
     */
    public boolean getEsSingle() { 
        return this.esSingle; 
    } 
    /**
     * Establece si la canción se lanzó como sencillo.
     * @param esSingle {@code true} si es un sencillo.
     */
    public void setEsSingle(boolean esSingle) { 
        this.esSingle = esSingle; 
    }
}
