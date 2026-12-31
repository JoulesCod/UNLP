package modelo;

/**
 * Representa el plan gratuito, que se asigna al crear una cuenta.
 * No permite descargas y emite publicidad.
 */
public class PlanGratuito extends Plan{
    
    /**
     * Instancia el plan con precio cero.
     */
    public PlanGratuito(){
        super("Plan Gratuito", 0.0);
    }

    @Override
    public boolean puedeDescargar(){
        return false;
    }

    @Override
    public boolean tienePublicidad(){
        return true;
    }
}
