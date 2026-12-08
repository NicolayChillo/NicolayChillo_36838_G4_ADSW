package logica.iterador;

import modelo.Estudiante;

import java.util.ArrayList;
import java.util.List;

/**
 * PATRON ITERATOR - Interfaz Iterator.
 *
 * Define el recorrido secuencial sobre una coleccion de estudiantes SIN
 * exponer su estructura interna (lista, arreglo, base de datos, etc.).
 *
 * El cliente solo conoce estas operaciones:
 *   - tieneSiguiente(): pregunta si queda un elemento por visitar.
 *   - siguiente():      devuelve el elemento actual y avanza.
 *   - reiniciar():      vuelve al inicio del recorrido.
 *
 * La vista, los reportes y la consola dejan de depender de List y de sus
 * indices: solo hablan con esta interfaz.
 */
public interface IteradorEstudiante {

    /** @return true si aun queda al menos un estudiante por recorrer. */
    boolean tieneSiguiente();

    /**
     * Devuelve el siguiente estudiante y avanza el cursor.
     *
     * @throws java.util.NoSuchElementException si no hay mas elementos.
     */
    Estudiante siguiente();

    /** Vuelve a colocar el cursor al inicio del recorrido. */
    void reiniciar();

    /**
     * Operacion de conveniencia: consume el iterador y devuelve los elementos
     * restantes en una lista. Util para APIs antiguas que aun reciben List,
     * pero la logica nueva debe preferir el recorrido con el iterador.
     */
    default List<Estudiante> recolectar() {
        List<Estudiante> resultado = new ArrayList<>();
        while (tieneSiguiente()) {
            resultado.add(siguiente());
        }
        return resultado;
    }
}
