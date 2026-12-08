package logica.iterador;

import modelo.Estudiante;

import java.util.List;

/**
 * PATRON ITERATOR - Iterador concreto: recorre solo los estudiantes APROBADOS.
 *
 * El criterio de aprobacion vive en el modelo (Estudiante.getResultado), por
 * lo que el iterador no duplica la regla de negocio.
 */
public class IteradorAprobados extends IteradorListaEstudiantes {

    public IteradorAprobados(List<Estudiante> elementos) {
        super(elementos, Estudiante::esAprobado);
    }
}
