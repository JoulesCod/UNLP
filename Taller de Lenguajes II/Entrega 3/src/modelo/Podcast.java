package modelo;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa un programa o canal de podcast dentro de la plataforma de streaming.
 * Funciona como contenedor que agrupa una colección de {@link EpisodioPodcast}.
 */
public class Podcast {
    private int id; 
    private String nombre; 
    private String descripcion; 
    private List<EpisodioPodcast> episodios;

    /**
     * Instancia un nuevo podcast generando su identificador único y su lista de episodios.
     * @param nombre Título o nombre del programa.
     * @param descripcion Breve reseña o sinopsis del podcast.
     */
    public Podcast(String nombre, String descripcion){
        this.nombre= nombre;
        this.descripcion= descripcion;
        this.id= 0;
        this.episodios= new ArrayList<>();
    }

    /**
     * Incorpora un nuevo {@link EpisodioPodcast} al programa.
     * @param e {@link EpisodioPodcast} a agregar.
     */
    public void agregarEpisodio(EpisodioPodcast e){
        if (e!=null){
            this.episodios.add(e);
        }
    }

    // --- Getters y setters ---
    /**
     * Devuelve la cantidad de episodios.
     * @return Cantidad de episodios.
     */
    public int getCantEpisodios(){
        return this.episodios.size();
    }
    /**
     * Devuelve los episodios del programa.
     * @return Episodios del programa.
     */
    public List<EpisodioPodcast> getEpisodios(){
        return this.episodios;
    }
    
    /**
     * Devuelve el identificador que asigna la base de datos.
     * @return Identificador que asigna la base de datos.
     */
    public int getId(){
        return this.id;
    }
    /**
     * Modifica el identificador que asigna la base de datos.
     * @param id Identificador que asigna la base de datos.
     */
    public void setId(int id) { 
        this.id = id; 
    }

    /**
     * Devuelve el nombre del programa.
     * @return Nombre del programa.
     */
    public String getNombre(){
        return this.nombre;
    }
    /**
     * Devuelve la descripción del programa.
     * @return Descripción del programa.
     */
    public String getDescripcion(){
        return this.descripcion;
    }
    /**
     * Modifica el nombre del programa. Ignora los textos nulos o vacíos.
     * @param nombre Nombre del programa.
     */
    public void setNombre(String nombre) { 
        if (nombre != null && !nombre.isBlank()) { 
            this.nombre = nombre; 
        } 
    } 
    /**
     * Modifica la descripción del programa. Ignora los textos nulos o vacíos.
     * @param descripcion Descripción del programa.
     */
    public void setDescripcion(String descripcion) { 
        if (descripcion != null && !descripcion.isBlank()) { 
            this.descripcion = descripcion; 
        } 
    } 
}

