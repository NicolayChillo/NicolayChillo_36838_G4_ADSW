package logica.comandos;

import datos.IRepositorioEstudiante;
import modelo.Estudiante;

/**
 * PATRÓN COMMAND - Comando Concreto: Eliminar estudiante.
 * Conserva una copia del estudiante eliminado para restaurarlo al deshacer.
 */
public class ComandoEliminarEstudiante implements ComandoEstudiante {
    private final IRepositorioEstudiante repositorio;
    private final Estudiante eliminado;

    public ComandoEliminarEstudiante(IRepositorioEstudiante repositorio, Estudiante eliminado) {
        this.repositorio = repositorio;
        this.eliminado = new Estudiante(eliminado);
    }

    @Override
    public boolean ejecutar() throws Exception {
        return repositorio.eliminar(eliminado.getId());
    }

    @Override
    public void deshacer() throws Exception {
        repositorio.guardar(new Estudiante(eliminado));
    }

    @Override
    public String getDescripcion() {
        return "Eliminar estudiante [" + eliminado.getId() + " - " + eliminado.getNombreCompleto() + "]";
    }
}
