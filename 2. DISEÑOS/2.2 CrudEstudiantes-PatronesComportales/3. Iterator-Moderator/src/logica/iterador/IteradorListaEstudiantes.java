package logica.iterador;

import modelo.Estudiante;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * PATRON ITERATOR - Iterador concreto base.
 *
 * Recorre una COPIA (snapshot) de la lista de estudiantes. Trabajar sobre una
 * copia evita errores si el repositorio cambia mientras se esta recorriendo.
 *
 * Implementa el recorrido con un cursor y una "lectura anticipada"
 * (look-ahead), necesaria para que tieneSiguiente() funcione correctamente
 * cuando hay un filtro.
 */
public class IteradorListaEstudiantes implements IteradorEstudiante {

    private final List<Estudiante> elementos;
    private final FiltroEstudiante filtro;

    private int cursor = 0;
    private Estudiante siguiente;
    private boolean preparado = false;

    public IteradorListaEstudiantes(List<Estudiante> elementos) {
        this(elementos, null);
    }

    public IteradorListaEstudiantes(List<Estudiante> elementos, FiltroEstudiante filtro) {
        this.elementos = elementos == null ? new ArrayList<>() : new ArrayList<>(elementos);
        this.filtro = filtro;
    }

    @Override
    public boolean tieneSiguiente() {
        if (preparado) {
            return true;
        }
        while (cursor < elementos.size()) {
            Estudiante candidato = elementos.get(cursor++);
            if (filtro == null || filtro.cumple(candidato)) {
                siguiente = candidato;
                preparado = true;
                return true;
            }
        }
        return false;
    }

    @Override
    public Estudiante siguiente() {
        if (!tieneSiguiente()) {
            throw new NoSuchElementException("El iterador de estudiantes no tiene mas elementos.");
        }
        Estudiante actual = siguiente;
        siguiente = null;
        preparado = false;
        return actual;
    }

    @Override
    public void reiniciar() {
        cursor = 0;
        siguiente = null;
        preparado = false;
    }
}
