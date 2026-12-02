package presentacion.mediador;

/**
 * PATRON MEDIATOR (MODERATOR) - Eventos que intercambian los colegas.
 *
 * Los componentes de la vista no llaman metodos de otros componentes: emiten
 * un evento y el mediador decide que hacer. Asi se elimina el acoplamiento
 * directo entre formulario, tabla, panel de bitacora, panel Flyweight, etc.
 */
public enum EventoCrud {
    REGISTRAR,
    ACTUALIZAR,
    ELIMINAR,
    LIMPIAR,
    SELECCIONAR,
    FILTRAR,
    CAMBIAR_ROL,
    REFRESCAR_BITACORA,
    REFRESCAR_FLYWEIGHT,
    REFRESCAR_TODO
}
