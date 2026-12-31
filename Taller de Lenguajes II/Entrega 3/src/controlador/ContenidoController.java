package controlador;

import dao.ContenidoDAO;
import dao.Factory;
import dao.UsuarioDAO;
import excepciones.BusquedaContenidoInvalidaException;
import java.util.ArrayList;
import java.util.List;
import modelo.*;

/**
 * Controlador que gestiona la publicación y consultas del catálogo de contenidos.
 */
public class ContenidoController {

    private ContenidoDAO contenidoDAO;
    private UsuarioDAO usuarioDAO;

    /**
     * Constructor que inicializa las instancias DAO de Contenido y Usuario
     */
    public ContenidoController() {
        this.contenidoDAO = Factory.getContenidoDAO();
        this.usuarioDAO = Factory.getUsuarioDAO();
    }

    /**
     * Publica un nuevo contenido (Canción, Podcast u Audiolibro) asociado a un Creador
     * @param tipo 1 para Canción, 2 para Podcast, 3 para Audiolibro
     * @param userName Username del usuario creador
     * @param titulo Título de la obra
     * @param nombreGenero Género temático o musical
     * @throws IllegalArgumentException Si algún parámetro es nulo, inválido o está duplicado
     */
    public void publicar(int tipo, String userName, String titulo, String nombreGenero) {
        // 1. Validar que los campos de texto no estén vacíos
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título del contenido no puede estar vacío.");
        }
        if (nombreGenero == null || nombreGenero.isBlank()) {
            throw new IllegalArgumentException("Debe especificar un género.");
        }

        // 2. Validar que el género exista dentro del Enum Genero
        Genero genero;
        try {
            genero = Genero.valueOf(nombreGenero.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("El género '" + nombreGenero + "' no es válido en el sistema.");
        }

        // 3. Validar que el creador exista y sea efectivamente un UsuarioCreador
        if (userName == null || userName.isBlank()) { 
            throw new IllegalArgumentException("El nombre de usuario del creador no puede estar vacío."); 
        }
        UsuarioConsumidor usuario = usuarioDAO.buscarPorNombreUsuario(userName.trim());
        if (usuario == null) {
            throw new IllegalArgumentException("No existe ningún usuario registrado con el username: " + userName);
        }
        if (!(usuario instanceof UsuarioCreador)) {
            throw new IllegalArgumentException("El usuario '" + userName + "' es Consumidor y no tiene perfil de Creador para publicar.");
        }
        UsuarioCreador creador = (UsuarioCreador) usuario;

        // 4. Validar que no exista un contenido duplicado para ese mismo creador
        if (contenidoDAO.buscarPorNombreYCreador(titulo.trim(), creador.getId()) != null) {
            throw new IllegalArgumentException("El creador '" + userName + "' ya tiene una obra publicada con el título '" + titulo + "'.");
        }

        // 5. Instanciar el tipo concreto según la selección
        Contenido nuevoContenido;
        int duracionEstimada = 180; // Segundos por defecto para la carga rápida

        if (tipo == 1) {
            nuevoContenido = new Cancion(titulo.trim(), duracionEstimada, genero, creador, "Letra no disponible", true);
        } else if (tipo == 2) {
            nuevoContenido = new EpisodioPodcast(titulo.trim(), duracionEstimada, genero, creador, "Resumen del episodio", 1);
        } else if (tipo == 3) {
            nuevoContenido = new Audiolibro(titulo.trim(), duracionEstimada, genero, creador, "Narrador no especificado", "Sinopsis no disponible", 1);
        } else {
            throw new IllegalArgumentException("Tipo de contenido no reconocido: " + tipo);
        }

        // 6. Persistir mediante el DAO
        contenidoDAO.guardar(nuevoContenido);
    }

    /**
     * Recupera la lista de contenidos filtrados por género.
     * 
     * @param nombreGenero Nombre del género a consultar
     * @return Lista de contenidos pertenecientes al género
     * @throws IllegalArgumentException Si el género está vacío
     */
    public List<Contenido> listarPorGenero(String nombreGenero) {
        if (nombreGenero == null || nombreGenero.isBlank()) {
            throw new IllegalArgumentException("El género a consultar no puede estar vacío.");
        }
        return contenidoDAO.listarPorGenero(nombreGenero.trim().toUpperCase());
    }

    /**
     * Obtiene el contenido con mayor número de reproducciones acumuladas.
     * 
     * @return Objeto Contenido más escuchado, o null si el catálogo está vacío
     */
    public Contenido obtenerMasReproducido() {
        return contenidoDAO.obtenerMasReproducido();
    }

    /**
     * Devuelve todo el catálogo de la plataforma.
     *
     * @return Lista con todos los contenidos publicados
     */
    public List<Contenido> listarTodos() {
        return contenidoDAO.listarTodos();
    }

    /**
     * Busca contenidos en todo el catálogo. Hay que indicar al menos un criterio.
     *
     * @param tipo Clase concreta buscada, o {@code null} para cualquiera
     * @param genero Género buscado, o {@code null} para cualquiera
     * @param titulo Texto que debe aparecer en el título
     * @param autor Texto que debe aparecer en el nombre del autor
     * @return Lista con los contenidos encontrados (vacía si no hay coincidencias)
     * @throws BusquedaContenidoInvalidaException Si no se indicó ningún criterio
     */
    public List<Contenido> buscar(Class<? extends Contenido> tipo, Genero genero, String titulo, String autor)
            throws BusquedaContenidoInvalidaException {
        boolean sinTitulo = titulo == null || titulo.isBlank();
        boolean sinAutor = autor == null || autor.isBlank();
        if (tipo == null && genero == null && sinTitulo && sinAutor) {
            throw new BusquedaContenidoInvalidaException(
                    "Indicá al menos un criterio: título, autor, tipo o género.");
        }
        return filtrar(listarTodos(), tipo, genero, titulo, autor);
    }

    /**
     * Filtra una lista de contenidos combinando varios criterios.
     * Los criterios nulos o vacíos no se aplican.
     *
     * @param contenidos Lista original, que no se modifica
     * @param tipo Clase concreta buscada (por ejemplo {@code Cancion.class})
     * @param genero Género buscado
     * @param titulo Texto que debe aparecer en el título
     * @param autor Texto que debe aparecer en el nombre de usuario, nombre o apellido del autor
     * @return Nueva lista con los contenidos que cumplen todos los criterios
     */
    public List<Contenido> filtrar(List<Contenido> contenidos, Class<? extends Contenido> tipo,
            Genero genero, String titulo, String autor) {
        List<Contenido> resultado = new ArrayList<>();
        for (Contenido c : contenidos) {
            UsuarioCreador a = c.getArtista();
            String nombresAutor = a.getNombreUsuario() + " " + a.getNombre() + " " + a.getApellido();
            if ((tipo == null || tipo.isInstance(c))
                    && (genero == null || c.getGenero() == genero)
                    && contieneTexto(c.getNombre(), titulo)
                    && contieneTexto(nombresAutor, autor)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    /**
     * Indica si un texto contiene a otro, sin distinguir mayúsculas. Lo vacío siempre coincide.
     */
    private boolean contieneTexto(String texto, String buscado) {
        return buscado == null || buscado.isBlank()
                || texto.toLowerCase().contains(buscado.trim().toLowerCase());
    }
}
