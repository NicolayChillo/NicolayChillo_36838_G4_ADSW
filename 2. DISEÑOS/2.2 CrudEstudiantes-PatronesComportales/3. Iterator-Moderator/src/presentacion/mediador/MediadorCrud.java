package presentacion.mediador;

/**
 * PATRON MEDIATOR (MODERATOR) - Interfaz Mediator.
 *
 * El mediador recibe notificaciones de cualquier colega y coordina la
 * reaccion del resto. Los colegas solo conocen esta interfaz; nunca conocen
 * a los demas colegas concretos.
 */
public interface MediadorCrud {

    /**
     * @param origen colega que emite el evento (puede ser null para eventos
     *               disparados por la ventana o por la barra de pestañas).
     * @param evento tipo de interaccion.
     * @param datos  informacion asociada (por ejemplo, el Estudiante elegido).
     */
    void notificar(ComponenteCrud origen, EventoCrud evento, Object datos);
}
