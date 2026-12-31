package modelo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** 
 * Representa un álbum musical que agrupa una colección de {@link Cancion}. 
 * Mantiene la información del lanzamiento y permite calcular métricas globales como la duración total.
 */
public class Album {
    private String nombre; 
    private int id;
    private LocalDate fechaLanzamiento;
    private List<Cancion> canciones;

    /**
     * Instancia un nuevo álbum generando su identificador único y su lista de canciones.
     * @param nombre Título del álbum.
     */
    public Album(String nombre){
        this.nombre= nombre;
        this.fechaLanzamiento= LocalDate.now();
        this.canciones= new ArrayList<>();
        this.id= 0; 
    }

    /**
     * Incorpora una nueva {@link Cancion} a la lista de canciones del álbum. 
     * @param c {@link Cancion} a agregar.
     */
    public void agregarCancion(Cancion c){
        if (c!=null){
            this.canciones.add(c);
        }
    }
    
    /**
     * Calcula la duración total del álbum sumando la duración individual de cada {@link Cancion}.
     * @return Duración total en segundos.
     */
    public int getDuracionTotal(){
        int total=0;
        for (Cancion c: canciones){
            if (c!=null){
                total+= c.getDuracionEnSegundos();
            }
        }
        return total;
    }

    @Override
    public String toString() { 
        int totalSeg = getDuracionTotal(); 
        int min = totalSeg / 60; 
        int seg = totalSeg % 60; 
        return String.format("Álbum: %s (%d canciones, %02d:%02d)", getNombre(), getCantidadCanciones(), min, seg); 
    }
 
    // --- Getters ---
    /**
     * Devuelve la cantidad de canciones del álbum.
     * @return Cantidad de canciones del álbum.
     */
    public int getCantidadCanciones(){
        return this.canciones.size();
    }
    
    /**
     * Devuelve el identificador que asigna la base de datos.
     * @return Identificador que asigna la base de datos.
     */
    public int getId() { 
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
     * Devuelve la lista de canciones del álbum.
     * @return Lista de canciones del álbum.
     */
    public List<Cancion> getCanciones(){
        return this.canciones;
    }
    /**
     * Modifica la lista de canciones del álbum. Ignora el valor {@code null}.
     * @param canciones Lista de canciones del álbum.
     */
    public void setCanciones(List<Cancion> canciones){
        if (canciones!=null){
            this.canciones= canciones;
        }
    }
    /**
     * Devuelve el título del álbum.
     * @return Título del álbum.
     */
    public String getNombre(){
        return this.nombre;
    }
    /**
     * Modifica el título del álbum. Ignora los textos nulos o vacíos.
     * @param nombre Título del álbum.
     */
    public void setNombre(String nombre) { 
        if (nombre != null && !nombre.isBlank()) { 
            this.nombre = nombre; 
        } 
    }
    /**
     * Devuelve la fecha de lanzamiento.
     * @return Fecha de lanzamiento.
     */
    public LocalDate getFechaLanzamiento(){
        return this.fechaLanzamiento;
    }
}
