package modelo;
import java.time.LocalDate;

/**
 * Clase abstracta base que representa cualquier contenido de audio publicable en la plataforma.
 * Define la estructura común para obras como {@link Cancion}, {@link EpisodioPodcast} y {@link Audiolibro},
 * almacenando sus métricas de interacción, reproducción y recaudación. 
 */
public abstract class Contenido {
    private int id;
    private int duracionEnSegundos;
    private int cantReproducciones;
    private String nombre;
    private LocalDate fechaLanzamiento;
    private Genero genero; 
    private UsuarioCreador creador;
    private int cantMeGusta;
    private double recaudadoTotal;
    private int reproduccionesMujeres;
    private int reproduccionesHombres;
    private String rutaAudio;
    
    /**
     * Constructor base para inicializar un nuevo contenido con sus métricas en cero. 
     * @param nombre Título o nombre del contenido.
     * @param duracionEnSegundos Duración total expresada en segundos. 
     * @param genero {@link Genero Género} temático o musical del contenido.
     * @param creador {@link UsuarioCreador} autor y dueño de la obra. 
     */
    public Contenido(String nombre, int duracionEnSegundos, Genero genero, UsuarioCreador creador){
        this.nombre= nombre;
        this.duracionEnSegundos= duracionEnSegundos;
        this.genero= genero;
        this.creador= creador;
        this.id= 0;
        this.fechaLanzamiento= LocalDate.now();
        this.cantReproducciones= 0;
        this.cantMeGusta= 0;
        this.recaudadoTotal=0;
        this.reproduccionesMujeres=0;
        this.reproduccionesHombres=0;
        this.rutaAudio = null;
    }

    /**
     * Describe la reproducción según el tipo concreto de contenido. La vista decide cómo mostrarla.
     * @return Texto con los datos propios de cada tipo de contenido.
     */
    public abstract String reproducirContenido();

    /**
     * Nombre del tipo de contenido, para mostrar en los listados.
     * @return "Canción", "Podcast" o "Audiolibro".
     */
    public abstract String getTipo();

    /**
     * Incrementa en una unidad el contador global de reproducciones del contenido.
     */
    public void incrementarReproducciones(){
        this.cantReproducciones++;
        this.recaudadoTotal+= 0.005;
    }

    /**
     * Incrementa en una unidad el contador total de me gusta recibidos. 
     */
    public void incrementarMeGusta(){
        this.cantMeGusta++;
    }

    /**
     * Descuenta un me gusta, sin bajar nunca de cero.
     */
    public void decrementarMeGusta(){
        if (this.cantMeGusta > 0){
            this.cantMeGusta--;
        }
    }

    /**
     * Determina la tendencia demográfica de los oyentes según el conteo por género.
     * @return Cadena que indica el género predominante ("Femenino", "Masculino" o "Equitativo"). 
     */
    public String getGeneroPredominaOyentes(){
        if (this.reproduccionesMujeres> this.reproduccionesHombres){
            return "Femenino";
        }else{
            if (this.reproduccionesHombres > this.reproduccionesMujeres){
                return "Masculino";
            }
        }
        return "Equitativo";
    }
    
    @Override
    public String toString() {
        int min = getDuracionEnSegundos() / 60;
        int seg = getDuracionEnSegundos() % 60;
        String autorNombre = (creador != null) ? creador.getNombreUsuario() : "Desconocido";
        return String.format("%s - %s (%02d:%02d) | Género: %s | Reproducciones: %d | Likes: %d",
                getNombre(), autorNombre, min, seg, getGenero(), getReproducciones(), getCantMeGusta());
    }

    // --Getters --
    /**
     * Devuelve la duración en segundos.
     * @return Duración en segundos.
     */
    public int getDuracionEnSegundos(){
        return this.duracionEnSegundos;
    }
    /**
     * Devuelve el género musical o temático.
     * @return Género musical o temático.
     */
    public Genero getGenero(){
        return this.genero;
    }
    /**
     * Devuelve la cantidad de "me gusta" recibidos.
     * @return Cantidad de "me gusta" recibidos.
     */
    public int getCantMeGusta() { 
        return this.cantMeGusta; 
    } 
    /**
     * Devuelve el monto total recaudado.
     * @return Monto total recaudado.
     */
    public double getRecaudadoTotal() { 
        return this.recaudadoTotal; 
    }
    /**
     * Devuelve la cantidad de reproducciones de mujeres.
     * @return Cantidad de reproducciones de mujeres.
     */
    public int getReproduccionesMujeres() { 
        return this.reproduccionesMujeres; 
    } 
    /**
     * Devuelve la cantidad de reproducciones de hombres.
     * @return Cantidad de reproducciones de hombres.
     */
    public int getReproduccionesHombres() { 
        return this.reproduccionesHombres; 
    } 
    /**
     * Devuelve la fecha de lanzamiento.
     * @return Fecha de lanzamiento.
     */
    public LocalDate getFechaLanzamiento() { 
        return this.fechaLanzamiento; 
    }
    /**
     * Devuelve el {@link UsuarioCreador} autor del contenido.
     * @return {@link UsuarioCreador} autor del contenido.
     */
    public UsuarioCreador getArtista() { 
        return this.creador; 
    } 
    /**
     * Devuelve el identificador que asigna la base de datos.
     * @return Identificador que asigna la base de datos.
     */
    public int getId() {
        return id;
    }
    /**
     * Devuelve el título del contenido.
     * @return Título del contenido.
     */
    public String getNombre() {
        return this.nombre;
    }
    /**
     * Devuelve la cantidad total de reproducciones.
     * @return Cantidad total de reproducciones.
     */
    public int getReproducciones() { 
        return this.cantReproducciones; 
    }

    // --- Setters --- 
    /**
     * Modifica el identificador que asigna la base de datos.
     * @param id Identificador que asigna la base de datos.
     */
    public void setId(int id) { 
        this.id = id; 
    }
    /**
     * Modifica el título del contenido. Ignora los textos nulos o vacíos.
     * @param nombre Título del contenido.
     */
    public void setNombre(String nombre) { 
        if (nombre != null && !nombre.isBlank()) { 
            this.nombre = nombre; 
        } 
    } 
    /**
     * Modifica la duración en segundos. Ignora los valores que no sean positivos.
     * @param duracionEnSegundos Duración en segundos.
     */
    public void setDuracionEnSegundos(int duracionEnSegundos) { 
        if (duracionEnSegundos > 0) { 
            this.duracionEnSegundos = duracionEnSegundos; 
        } 
    } 
    /**
     * Modifica el género musical o temático. Ignora el valor {@code null}.
     * @param genero Género musical o temático.
     */
    public void setGenero(Genero genero) { 
        if (genero != null) { 
            this.genero = genero; 
        } 
    } 
    /**
     * Modifica el {@link UsuarioCreador} autor del contenido. Ignora el valor {@code null}.
     * @param creador {@link UsuarioCreador} autor del contenido.
     */
    public void setCreador(UsuarioCreador creador) { 
        if (creador != null) { 
            this.creador = creador; 
        } 
    } 
    /**
     * Modifica la cantidad de "me gusta" recibidos. Ignora los valores negativos.
     * @param cantMeGusta Cantidad de "me gusta" recibidos.
     */
    public void setCantMeGusta(int cantMeGusta) { 
        if (cantMeGusta >= 0) { 
            this.cantMeGusta = cantMeGusta; 
        } 
    } 
    /**
     * Modifica el monto total recaudado. Ignora los valores que no sean positivos.
     * @param recaudadoTotal Monto total recaudado.
     */
    public void setRecaudadoTotal(double recaudadoTotal) { 
        if (recaudadoTotal > 0) { 
            this.recaudadoTotal = recaudadoTotal; 
        } 
    } 
    /**
     * Modifica la cantidad de reproducciones de mujeres. Ignora los valores negativos.
     * @param reproduccionesMujeres Cantidad de reproducciones de mujeres.
     */
    public void setReproduccionesMujeres(int reproduccionesMujeres) { 
        if (reproduccionesMujeres >= 0) { 
            this.reproduccionesMujeres = reproduccionesMujeres; 
        } 
    } 
    /**
     * Modifica la cantidad de reproducciones de hombres. Ignora los valores negativos.
     * @param reproduccionesHombres Cantidad de reproducciones de hombres.
     */
    public void setReproduccionesHombres(int reproduccionesHombres) { 
        if (reproduccionesHombres >= 0) { 
            this.reproduccionesHombres = reproduccionesHombres; 
        } 
    } 
    /**
     * Modifica la cantidad total de reproducciones. Ignora los valores negativos.
     * @param cantReproducciones Cantidad total de reproducciones.
     */
    public void setReproducciones(int cantReproducciones){
        if (cantReproducciones >= 0) { 
            this.cantReproducciones = cantReproducciones; 
        } 
    }
    /**
     * Modifica la fecha de lanzamiento.
     * @param fecha Fecha de lanzamiento.
     */
    public void setFechaLanzamiento(LocalDate fecha){
        this.fechaLanzamiento= fecha;
    }

    /**
     * Obtiene la ruta relativa del archivo de audio asociado en disco.
     * @return Ruta relativa (por ejemplo, {@code "audio/tema.mp3"}), o {@code null} si no tiene.
     */
    public String getRutaAudio() {
        return this.rutaAudio;
    }
    /**
     * Asigna la ruta relativa del archivo de audio en disco.
     * @param rutaAudio Ruta relativa dentro de la carpeta {@code audio}.
     */
    public void setRutaAudio(String rutaAudio) {
        if (rutaAudio != null && !rutaAudio.isBlank()) {
            this.rutaAudio = rutaAudio.trim();
        }
    }
}