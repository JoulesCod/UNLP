package modelo;

/**
 * Clase abstracta que define la estructura base para los planes de suscripción.
 * Permite consultar si el nivel de suscripción admite descargas offline y si incluye anuncios.
 */
public abstract class Plan {
    private String nombre;
    private double precioMensual;

    /**Constructor base para un plan de suscripción. 
     * @param nombre Nombre descriptivo del plan.
     * @param precioMensual Tarifa mensual base.
     */
    public Plan(String nombre, double precioMensual){
        this.nombre= nombre;
        this.precioMensual= precioMensual;
    }

    /**
     * Determina si el plan habilita descargas offline. 
     * @return {@code true} si permite descargas, {@code false} en caso contrario. 
     */
    public abstract boolean puedeDescargar();

    /**
     * Indica si la reproducción con este plan emite anuncios publicitarios.
     * @return {@code true} si incluye publicidad, {@code false} si es libre de anuncios. 
     */
    public abstract boolean tienePublicidad();

    @Override
    public String toString() { 
        return getNombre() + " ($" + getPrecioMensual() + " al mes)"; 
    }

    // ---Getters y setters ---
    /**
     * Devuelve el nombre del plan.
     * @return Nombre del plan.
     */
    public String getNombre() {
        return this.nombre;
    }
    /**
     * Modifica el nombre del plan.
     * @param nombre Nombre del plan.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    /**
     * Devuelve el precio mensual.
     * @return Precio mensual.
     */
    public double getPrecioMensual() {
        return this.precioMensual;
    }
    /**
     * Modifica el precio mensual.
     * @param precioMensual Precio mensual.
     */
    public void setPrecioMensual(double precioMensual) {
        this.precioMensual = precioMensual;
    }

}
