package logica.iterador;

import modelo.Estudiante;

import java.util.List;

/**
 * PATRON ITERATOR - Iterador concreto: recorre los estudiantes de una carrera.
 */
public class IteradorPorCarrera extends IteradorListaEstudiantes {

    public IteradorPorCarrera(List<Estudiante> elementos, String codigoCarrera) {
        super(elementos, e -> e.getCarrera() != null
                && e.getCarrera().getCodigo().equalsIgnoreCase(codigoCarrera));
    }
}
