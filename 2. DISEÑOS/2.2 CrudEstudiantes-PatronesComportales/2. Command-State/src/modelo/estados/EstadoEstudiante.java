package modelo.estados;

import modelo.Estudiante;

/**
 * PATRÓN STATE - Estado (State).
 *
 * Define la interfaz común para los distintos estados académicos de un
 * estudiante. Cada estado concreto encapsula:
 *  - Si el estudiante permite editar sus datos/notas.
 *  - Las transiciones válidas hacia otros estados.
 */
public interface EstadoEstudiante {
    String getNombre();
    String getDescripcion();
    boolean puedeEditarDatos();

    void activar(Estudiante estudiante);
    void suspender(Estudiante estudiante);
    void graduar(Estudiante estudiante);
    void retirar(Estudiante estudiante);
}
