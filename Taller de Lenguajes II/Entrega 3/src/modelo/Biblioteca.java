package modelo;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona la colección privada de listas de reproducción de un {@link UsuarioConsumidor}.
 * Administra tanto las {@link Playlist} creadas como la lista especial de favoritos.
 */

public class Biblioteca {
    private List<Playlist> playlistsGenerales;
    private Playlist playlistMeGusta;

    /**
     * Inicializa la biblioteca instanciando la lista de colecciones generales 
     * y la {@link Playlist} especial de favoritos. 
     * @param user {@link UsuarioConsumidor} dueño de la biblioteca.
     */
    public Biblioteca(UsuarioConsumidor user){
        this.playlistsGenerales= new ArrayList<>();
        this.playlistMeGusta= new Playlist("Me gusta", user);
    }

    /**Instancia e incorpora una nueva {@link Playlist} a la biblioteca personal. 
     * @param nombre Nombre descriptivo para la nueva lista.
     * @param creador {@link UsuarioConsumidor} propietario de la lista.
     * @return La {@link Playlist} creada e incorporada, o {@code null} si falta algún dato. 
     */
    public Playlist crearPlaylist(String nombre, UsuarioConsumidor creador){
        if (nombre == null || nombre.isBlank() || creador == null) { 
            return null; 
        }
        Playlist p= new Playlist(nombre,creador);
        this.playlistsGenerales.add(p);
        return p;
    }

    /**Incorpora un {@link Contenido} a una {@link Playlist} específica de la biblioteca. 
     * @param p {@link Playlist} destino. 
     * @param c {@link Contenido} a agregar.
     */
    public void agregarAPlaylist(Playlist p, Contenido c){
        if (p!=null && c!=null){
            p.agregarContenido(c);
        }
    }

    /**Registra un {@link Contenido} en la lista de favoritos e incrementa sus métricas.
     * @param c {@link Contenido} a marcar con "Me Gusta".
     */
    public void marcarMeGusta(Contenido c){
        if (c!=null){ 
            this.playlistMeGusta.agregarContenido(c);
            c.incrementarMeGusta();
        }
    }

    /**Remueve una {@link Playlist} de la biblioteca personal del usuario. 
     * La lista especial de favoritos no se puede eliminar.
     * @param p {@link Playlist} a eliminar.
     * @return {@code true} si se eliminó, {@code false} si no existía o es la lista "Me gusta".
     */
    public boolean eliminarPlaylist(Playlist p){
        return p != null && !p.equals(playlistMeGusta) && this.playlistsGenerales.remove(p);
    }

    /**Busca y retorna una {@link Playlist} por su nombre. 
     * @param nombre Nombre de la playlist buscada.
     * @return La {@link Playlist} encontrada, o {@code null} si no existe. 
     */
    public Playlist getPlaylist(String nombre){
        if (nombre==null){
            return null;
        }
        if (this.playlistMeGusta.getNombre().equalsIgnoreCase(nombre)){
            return this.playlistMeGusta;
        }
        for (Playlist p: playlistsGenerales){
            if (p.getNombre().equalsIgnoreCase(nombre)){
                return p;
            }
        }
        return null;
    }

    // --- Getters y setters ---
    /**
     * Devuelve la lista especial de favoritos.
     * @return Lista especial de favoritos.
     */
    public Playlist getMeGusta(){
        return this.playlistMeGusta;
    }
    /**
     * Modifica la lista especial de favoritos. Ignora el valor {@code null}.
     * @param playlistMeGusta Lista especial de favoritos.
     */
    public void setMeGusta(Playlist playlistMeGusta) { 
        if (playlistMeGusta != null) { 
            this.playlistMeGusta = playlistMeGusta; 
        } 
    }
    /**
     * Devuelve las playlists creadas por el usuario, sin incluir la de favoritos.
     * @return Playlists creadas por el usuario, sin incluir la de favoritos.
     */
    public List<Playlist> getPlaylists(){
        return this.playlistsGenerales;
    }
    /**
     * Modifica las playlists creadas por el usuario. Ignora el valor {@code null}.
     * @param playlistsGenerales Playlists creadas por el usuario.
     */
    public void setPlaylists(List<Playlist> playlistsGenerales){
        if (playlistsGenerales != null){
            this.playlistsGenerales= playlistsGenerales;
        }
    }
    
}
