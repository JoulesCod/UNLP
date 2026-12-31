package modelo;

/**
 * Representa un audiolibro en la plataforma de streaming.
 * Hereda de {@link Contenido} y añade información específica sobre la narración, 
 * la sinopsis y la cantidad de capítulos.
 */
public class Audiolibro extends Contenido{
    private String narrador;
    private String sinopsis;
    private int cantCapitulos;

    /**
     * Instancia un nuevo audiolibro inicializando los atributos de la superclase y los propios. 
     * @param nombre Título del audiolibro.
     * @param duracionEnSegundos Duración total en segundos.
     * @param genero {@link Genero Género} o categoría temática.
     * @param creador {@link UsuarioCreador} autor de la obra (se asigna como creador).
     * @param narrador Nombre de la persona que narra el audiolibro.
     * @param sinopsis Resumen descriptivo de la obra.
     * @param cantCapitulos Número total de capítulos.
     */
    public Audiolibro(String nombre, int duracionEnSegundos, Genero genero, 
    UsuarioCreador creador, String narrador, String sinopsis, int cantCapitulos){
        super(nombre, duracionEnSegundos, genero, creador);
        this.narrador= narrador;
        this.cantCapitulos= cantCapitulos;
        this.sinopsis= sinopsis;
    }

    /**
     * Describe la reproducción del audiolibro con sus datos propios.
     * @return Texto a mostrar por la vista.
     */
    @Override 
    public String reproducirContenido(){
        return "Reproduciendo el audiolibro "+getNombre()+", narrado por "
        +getNarrador()+" y con "+getCantCapitulos()+" capítulos.";
    }

    @Override
    public String getTipo(){
        return "Audiolibro";
    }

    // ---Getters---
    /**
     * Devuelve el nombre de quien narra.
     * @return Nombre de quien narra.
     */
    public String getNarrador(){
        return this.narrador;
    }
    /**
     * Modifica el nombre de quien narra. Ignora los textos nulos o vacíos.
     * @param narrador Nombre de quien narra.
     */
    public void setNarrador(String narrador) { 
        if (narrador != null && !narrador.isBlank()) { 
            this.narrador = narrador; 
        } 
    }
    /**
     * Devuelve el resumen de la obra.
     * @return Resumen de la obra.
     */
    public String getSinopsis(){
        return this.sinopsis;
    }
    /**
     * Modifica el resumen de la obra. Ignora los textos nulos o vacíos.
     * @param sinopsis Resumen de la obra.
     */
    public void setSinopsis(String sinopsis) { 
        if (sinopsis != null && !sinopsis.isBlank()) { 
            this.sinopsis = sinopsis; 
        } 
    }
    /**
     * Devuelve la cantidad de capítulos.
     * @return Cantidad de capítulos.
     */
    public int getCantCapitulos(){
        return this.cantCapitulos;
    }
    /**
     * Modifica la cantidad de capítulos. Ignora los valores que no sean positivos.
     * @param cantCapitulos Cantidad de capítulos.
     */
    public void setCantCapitulos(int cantCapitulos) { 
        if (cantCapitulos > 0) { 
            this.cantCapitulos = cantCapitulos; 
        } 
    }
}
