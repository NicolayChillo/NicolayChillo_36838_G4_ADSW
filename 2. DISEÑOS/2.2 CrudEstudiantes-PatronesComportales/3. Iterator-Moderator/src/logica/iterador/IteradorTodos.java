package logica.iterador;

import modelo.Estudiante;

import java.util.List;

/**
 * PATRON ITERATOR - Iterador concreto: recorre TODOS los estudiantes.
 */
public class IteradorTodos extends IteradorListaEstudiantes {

    public IteradorTodos(List<Estudiante> elementos) {
        super(elementos);
    }
}
