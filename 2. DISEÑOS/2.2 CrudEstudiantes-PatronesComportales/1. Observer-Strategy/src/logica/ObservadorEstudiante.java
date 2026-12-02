package logica;

import modelo.Estudiante;

/**
 * PATRON OBSERVER - Observador (Observer).
 *
 * Define el contrato que deben cumplir los objetos interesados en recibir
 * notificaciones cuando una operacion CRUD sobre estudiantes se completa
 * correctamente.
 */
public interface ObservadorEstudiante {
    String REGISTRADO = "REGISTRADO";
    String ACTUALIZADO = "ACTUALIZADO";
    String ELIMINADO = "ELIMINADO";

    /**
     * Recibe la notificacion de un evento CRUD exitoso.
     *
     * @param evento     REGISTRADO, ACTUALIZADO o ELIMINADO.
     * @param estudiante estudiante afectado por la operacion.
     */
    void actualizar(String evento, Estudiante estudiante);
}
