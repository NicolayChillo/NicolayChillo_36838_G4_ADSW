package modelo;

/**
 * Roles de usuario utilizados por el Proxy de proteccion.
 */
public enum Rol {
    ADMINISTRADOR,  // Puede registrar, actualizar, eliminar y consultar
    CONSULTA        // Solo puede consultar (listar)
}
