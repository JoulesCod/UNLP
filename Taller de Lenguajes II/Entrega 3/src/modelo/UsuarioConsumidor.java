package modelo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa a un usuario consumidor en la plataforma de streaming.
 * Gestiona sus colecciones personales a traves de su {@link Biblioteca}, 
 * su {@link Plan} de suscripción actual y su historial de escuchas. 
 */
public class UsuarioConsumidor {
    private int id;
    private String nombreUsuario;
    private String nombre;
    private String apellido;
    private String email;
    private LocalDate fechaInicioCuenta;
    private Plan plan;
    private List<Reproduccion> historial;
    private Biblioteca biblioteca;
    private String contrasena;

    
    /** 
     * Inicializa un nuevo usuario consumidor asignándole un {@link PlanGratuito} default
     * y el identificador en cero, hasta que lo asigne la base de datos.
     *  @param nombreUsuario Nombre de usuario para identificarse en la plataforma.
     *  @param nombre Nombre de pila.
     *  @param apellido      Apellido del usuario.
     *  @param email Correo electrónico del usuario. 
     *  @param contrasena    Contraseña de acceso.
     */
    public UsuarioConsumidor(String nombreUsuario, String nombre, String apellido, String email, String contrasena){
        this.nombreUsuario= nombreUsuario;
        this.nombre= nombre;
        this.apellido= apellido;
        this.email= email;
        this.contrasena = contrasena;

        this.id = 0; // Como en SQLite las tablas usan `id INTEGER PRIMARY KEY AUTOINCREMENT`, en Java el `id` debe ser un **int** que inicie en `0` (o no asignado) y que luego el DAO le asigne el número real generado por la base de datos tras el `INSERT`.
        this.fechaInicioCuenta= LocalDate.now();
        this.biblioteca= new Biblioteca(this);
        this.historial= new ArrayList<>();
        this.plan= new PlanGratuito(); 
    }

    /**
     * Crea y registra una nueva lista de reproducción en la {@link Biblioteca}.
     * @param nombre Nombre descriptivo para la nueva {@link Playlist}. 
     * @return La {@link Playlist} creada e incorporada a la biblioteca. 
     */
    public Playlist crearPlaylist(String nombre){
        return this.biblioteca.crearPlaylist(nombre,this);
    }
    
    /**
     * Añade un {@link Contenido} a una {@link Playlist} guardada en la {@link Biblioteca}.
     * @param p {@link Playlist} destino donde se agregará el elemento.
     * @param c {@link Contenido} a incorporar en la lista. 
     */
    public void agregarAPlaylist(Playlist p, Contenido c){
        if (c!=null && p!=null){
            this.biblioteca.agregarAPlaylist(p,c);
        }
    }

    /**
     * Marca un {@link Contenido} como favorito guardándolo en la sección correspondiente de la {@link Biblioteca}.
     * @param c {@link Contenido} a marcar con "Me Gusta". 
     */
    public void marcarMeGusta(Contenido c){
        if (c!=null){
            this.biblioteca.marcarMeGusta(c);
        }
    }

    /**
     * Reproduce un {@link Contenido}: actualiza sus métricas
     * y {@link #registrarEscucha(Contenido) registra el evento} en el historial personal. 
     * El sonido lo emite {@link util.ReproductorAudio}, el modelo solo lleva la cuenta.
     * @param c {@link Contenido} que se reproducirá. 
     */
    public void reproducirContenido(Contenido c){
        if (c!=null){
            c.incrementarReproducciones();
            registrarEscucha(c);
        }
    }

    /**
     * Añade un nuevo registro de {@link Reproduccion} al historial reciente del usuario.
     * @param c {@link Contenido} escuchado por el usuario. 
     */
    public void registrarEscucha(Contenido c){
        if (c!=null){
            this.historial.add(new Reproduccion(c));
        }
    }
    
    @Override public String toString() { 
        return String.format("Usuario: %s (ID: %d) | Email: %s | Plan: %s", 
        getNombreUsuario(), getId(), getEmail(), plan.getNombre()); 
    }

    // --- Getters y Setters
    /**
     * Devuelve el correo electrónico.
     * @return Correo electrónico.
     */
    public String getEmail(){
        return this.email;
    }
    /**
     * Devuelve la fecha de creación de la cuenta.
     * @return Fecha de creación de la cuenta.
     */
    public LocalDate getFechaInicioCuenta(){
        return this.fechaInicioCuenta;
    }
    /**
     * Devuelve el historial de escuchas.
     * @return Historial de escuchas.
     */
    public List<Reproduccion> getHistorial(){
        return this.historial;
    }
    /**
     * Devuelve la {@link Biblioteca} personal.
     * @return {@link Biblioteca} personal.
     */
    public Biblioteca getBiblioteca(){
        return this.biblioteca;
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
     * Devuelve el nombre de usuario con el que inicia sesión.
     * @return Nombre de usuario con el que inicia sesión.
     */
    public String getNombreUsuario(){
        return this.nombreUsuario;
    }
    /**
     * Devuelve el nombre de pila.
     * @return Nombre de pila.
     */
    public String getNombre(){
        return this.nombre;
    }
    /**
     * Devuelve el apellido.
     * @return Apellido.
     */
    public String getApellido(){
        return this.apellido;
    }

    /**
     * Devuelve la contraseña de acceso.
     * @return Contraseña de acceso.
     */
    public String getContrasena() {
        return this.contrasena;
    }

    /**
     * Modifica la contraseña de acceso. Ignora los textos nulos o vacíos.
     * @param contrasena Contraseña de acceso.
     */
    public void setContrasena(String contrasena) {
        if (contrasena != null && !contrasena.isBlank()) {
            this.contrasena = contrasena;
        }
    }

    /**
     * Devuelve el {@link Plan} de suscripción actual.
     * @return {@link Plan} de suscripción actual.
     */
    public Plan getPlan(){
        return this.plan;
    }
    /**
     * Modifica el nombre de usuario con el que inicia sesión. Ignora los textos nulos o vacíos.
     * @param nombreUsuario Nombre de usuario con el que inicia sesión.
     */
    public void setNombreUsuario(String nombreUsuario) {
        if (nombreUsuario != null && !nombreUsuario.isBlank()) {
            this.nombreUsuario = nombreUsuario;
        }
    }
    /**
     * Modifica el correo electrónico. Ignora los textos nulos o vacíos.
     * @param email Correo electrónico.
     */
    public void setEmail(String email) {
        if (email != null && !email.isBlank()) {
            this.email = email;
        }
    }
    /**
     * Modifica el {@link Plan} de suscripción actual. Ignora el valor {@code null}.
     * @param plan {@link Plan} de suscripción actual.
     */
    public void setPlan(Plan plan) {
        if (plan != null) {
            this.plan = plan;
        }
    }
}
