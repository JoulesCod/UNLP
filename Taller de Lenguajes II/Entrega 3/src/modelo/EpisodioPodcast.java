package modelo;

/**
 * Representa un episodio de un podcast dentro de la plataforma de streaming.
 * Hereda de {@link Contenido} y añade detalles propios de la emisión como número de episodio, 
 * resumen temático e invitado especial.
 */
public class EpisodioPodcast extends Contenido{
    private int numeroEpisodio;
    private String resumen; 
    private String invitado;
    
    /**
     * Constructor completo para un episodio con invitado especial. 
     * @param nombre Título del episodio. 
     * @param duracionEnSegundos Duración total en segundos.
     * @param genero {@link Genero Género} o categoría temática.
     * @param creador {@link UsuarioCreador} o conductor del podcast.
     * @param resumen Breve descripción del tema abordado en el episodio.
     * @param invitado Nombre del invitado especial (puede ser {@code null}). 
     * @param numeroEpisodio Número ordinal del episodio.
     */
    public EpisodioPodcast(String nombre, int duracionEnSegundos, Genero genero, 
    UsuarioCreador creador, String resumen, String invitado, int numeroEpisodio){
        super(nombre,duracionEnSegundos,genero,creador);
        this.numeroEpisodio= numeroEpisodio;
        this.invitado= invitado;
        this.resumen= resumen;
    }

    /**
     * Constructor sobrecargado para un episodio sin invitado especial. 
     * @param nombre Título del episodio.
     * @param duracionEnSegundos Duración total en segundos.
     * @param genero {@link Genero Género} o categoría temática.
     * @param creador {@link UsuarioCreador} o conductor del podcast. 
     * @param resumen Breve descripción del tema abordado.
     * @param numeroEpisodio Número ordinal del episodio.
     */
    public EpisodioPodcast(String nombre, int duracionEnSegundos, Genero genero, 
    UsuarioCreador creador, String resumen, int numeroEpisodio){
        this(nombre, duracionEnSegundos, genero, creador, resumen, null, numeroEpisodio);
    }

    /**
     * Describe la reproducción del episodio con sus datos propios.
     * @return Texto a mostrar por la vista.
     */
    @Override 
    public String reproducirContenido(){
        String textoInvitado = (invitado != null && !invitado.isBlank())
                ? " | Invitado: " + getInvitado() : "";
        return "Reproduciendo el episodio n° " + getNumeroEpisodio() + ": " + getNombre() + textoInvitado;
    }

    @Override
    public String getTipo(){
        return "Podcast";
    }

    // ---Getters ----
    /**
     * Devuelve el número de episodio.
     * @return Número de episodio.
     */
    public int getNumeroEpisodio(){
        return this.numeroEpisodio;
    }
    /**
     * Devuelve el nombre del invitado.
     * @return Nombre del invitado, o {@code null} si no tiene.
     */
    public String getInvitado(){
        return this.invitado;
    }
    /**
     * Devuelve el resumen del episodio.
     * @return Resumen del episodio.
     */
    public String getResumen(){
        return this.resumen;
    }
    /**
     * Modifica el resumen del episodio. Ignora los textos nulos o vacíos.
     * @param resumen Resumen del episodio.
     */
    public void setResumen(String resumen){
        if (resumen != null && !resumen.isBlank()){
            this.resumen= resumen;
        }
    }
    /**
     * Modifica el número de episodio. Ignora los valores que no sean positivos.
     * @param numeroEpisodio Número de episodio.
     */
    public void setNumeroEpisodio(int numeroEpisodio) { 
        if (numeroEpisodio > 0) { 
            this.numeroEpisodio = numeroEpisodio; 
        } 
    }
    /**
     * Modifica el nombre del invitado. Admite {@code null} si no tiene.
     * @param invitado Nombre del invitado.
     */
    public void setInvitado(String invitado) { 
        this.invitado = invitado; 
    }
}
