package logica.iterador;

import modelo.Estudiante;

import java.util.List;
import java.util.function.Supplier;

/**
 * PATRON ITERATOR - Agregado concreto.
 *
 * Es el punto de creacion de los iteradores. Recibe una FUENTE de estudiantes
 * (la cual consulta el repositorio cada vez que se pide un iterador) para que
 * el recorrido siempre vea los datos mas recientes.
 *
 * Al centralizar aqui la creacion de iteradores, la vista y los reportes ya
 * no conocen la lista interna del repositorio: solo piden "un iterador".
 */
public class CatalogoEstudiantes implements AgregadoEstudiantes {

    private final Supplier<List<Estudiante>> fuente;

    public CatalogoEstudiantes(Supplier<List<Estudiante>> fuente) {
        this.fuente = fuente;
    }

    @Override
    public IteradorEstudiante crearIterador() {
        return new IteradorTodos(fuente.get());
    }

    @Override
    public IteradorEstudiante crearIterador(FiltroEstudiante filtro) {
        return new IteradorListaEstudiantes(fuente.get(), filtro);
    }

    /** Iterador listo para usar: solo estudiantes aprobados. */
    public IteradorEstudiante iteradorAprobados() {
        return new IteradorAprobados(fuente.get());
    }

    /** Iterador listo para usar: solo estudiantes de una carrera. */
    public IteradorEstudiante iteradorPorCarrera(String codigoCarrera) {
        return new IteradorPorCarrera(fuente.get(), codigoCarrera);
    }

    /** Iterador listo para usar: busqueda por texto. */
    public IteradorEstudiante iteradorBusqueda(String texto) {
        return new IteradorBusqueda(fuente.get(), texto);
    }
}
