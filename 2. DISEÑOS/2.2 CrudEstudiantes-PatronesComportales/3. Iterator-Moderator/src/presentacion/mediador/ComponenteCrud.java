package presentacion.mediador;

/**
 * PATRON MEDIATOR (MODERATOR) - Interfaz Colega.
 *
 * Todo componente que participa en la interaccion (formulario, tabla,
 * paneles) implementa esta interfaz. Guarda una referencia al mediador y
 * publica eventos a traves de el, en lugar de invocar directamente a otros
 * componentes.
 */
public interface ComponenteCrud {

    void setMediador(MediadorCrud mediador);

    MediadorCrud getMediador();

    /** Publica un evento al mediador para que coordine la reaccion. */
    default void enviar(EventoCrud evento, Object datos) {
        MediadorCrud mediador = getMediador();
        if (mediador != null) {
            mediador.notificar(this, evento, datos);
        }
    }
}
