package logica.comandos;

import datos.IRepositorioEstudiante;
import modelo.Estudiante;

/**
 * PATRÓN COMMAND - Comando Concreto: Actualizar estudiante.
 * Guarda la instantánea previa para poder restaurarla al deshacer.
 */
public class ComandoActualizarEstudiante implements ComandoEstudiante {
    private final IRepositorioEstudiante repositorio;
    private final Estudiante anterior;
    private final Estudiante actualizado;

    public ComandoActualizarEstudiante(IRepositorioEstudiante repositorio,
                                       Estudiante anterior,
                                       Estudiante actualizado) {
        this.repositorio = repositorio;
        this.anterior = new Estudiante(anterior);
        this.actualizado = new Estudiante(actualizado);
    }

    @Override
    public boolean ejecutar() throws Exception {
        if (!anterior.puedeEditarDatos()) {
            throw new IllegalStateException(
                    "No se puede modificar al estudiante " + anterior.getNombreCompleto()
                            + " porque está en estado '" + anterior.getNombreEstado()
                            + "'. Reactívelo primero.");
        }
        return repositorio.actualizar(new Estudiante(actualizado));
    }

    @Override
    public void deshacer() throws Exception {
        repositorio.actualizar(new Estudiante(anterior));
    }

    @Override
    public String getDescripcion() {
        return "Actualizar estudiante [" + actualizado.getId() + " - " + actualizado.getNombreCompleto() + "]";
    }
}
