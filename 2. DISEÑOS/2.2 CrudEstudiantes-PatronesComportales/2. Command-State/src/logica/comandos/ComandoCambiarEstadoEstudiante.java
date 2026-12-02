package logica.comandos;

import datos.IRepositorioEstudiante;
import modelo.Estudiante;
import modelo.estados.TransicionEstado;

/**
 * PATRÓN COMMAND - Comando Concreto: Cambiar estado académico (State).
 * Une Command y State permitiendo deshacer y rehacer transiciones de estado.
 */
public class ComandoCambiarEstadoEstudiante implements ComandoEstudiante {
    private final IRepositorioEstudiante repositorio;
    private final Estudiante anterior;
    private final TransicionEstado transicion;
    private String estadoResultante;

    public ComandoCambiarEstadoEstudiante(IRepositorioEstudiante repositorio,
                                          Estudiante anterior,
                                          TransicionEstado transicion) {
        this.repositorio = repositorio;
        this.anterior = new Estudiante(anterior);
        this.transicion = transicion;
        this.estadoResultante = anterior.getNombreEstado();
    }

    @Override
    public boolean ejecutar() throws Exception {
        Estudiante copia = new Estudiante(anterior);
        transicion.aplicar(copia);
        estadoResultante = copia.getNombreEstado();
        return repositorio.actualizar(copia);
    }

    @Override
    public void deshacer() throws Exception {
        repositorio.actualizar(new Estudiante(anterior));
    }

    @Override
    public String getDescripcion() {
        return "Cambiar estado [" + anterior.getId() + ": "
                + anterior.getNombreEstado() + " -> " + estadoResultante + "]";
    }
}
