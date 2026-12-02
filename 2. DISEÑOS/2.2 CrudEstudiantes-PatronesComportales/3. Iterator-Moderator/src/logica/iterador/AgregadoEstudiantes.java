package logica.iterador;

/**
 * PATRON ITERATOR - Interfaz Aggregate (agregado).
 *
 * Declara la fabrica de iteradores. El cliente pide un iterador al agregado y
 * no necesita saber si por dentro se usa una lista, un arreglo o cualquier
 * otra estructura de almacenamiento.
 */
public interface AgregadoEstudiantes {

    /** Crea un iterador que recorre todos los estudiantes. */
    IteradorEstudiante crearIterador();

    /** Crea un iterador que recorre solo los estudiantes que cumplen el filtro. */
    IteradorEstudiante crearIterador(FiltroEstudiante filtro);
}
