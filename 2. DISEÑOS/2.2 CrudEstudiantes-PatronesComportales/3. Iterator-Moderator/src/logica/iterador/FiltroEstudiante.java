package logica.iterador;

import modelo.Estudiante;

/**
 * PATRON ITERATOR - Criterio de filtrado opcional.
 *
 * Permite crear iteradores que solo visitan los estudiantes que cumplen una
 * condicion. Es la pieza que hace que el patron sea reutilizable: el algoritmo
 * de recorrido (IteradorListaEstudiantes) no cambia, solo cambia el criterio.
 */
@FunctionalInterface
public interface FiltroEstudiante {

    /** @return true si el estudiante debe ser visitado por el iterador. */
    boolean cumple(Estudiante estudiante);
}
