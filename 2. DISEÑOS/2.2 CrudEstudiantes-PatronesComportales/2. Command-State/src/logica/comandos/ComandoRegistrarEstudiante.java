package logica.comandos;

import datos.IRepositorioEstudiante;
import modelo.Estudiante;

/**
 * PATRÓN COMMAND - Comando Concreto: Registrar estudiante.
 */
public class ComandoRegistrarEstudiante implements ComandoEstudiante {
    private final IRepositorioEstudiante repositorio;
    private final Estudiante estudiante;

    public ComandoRegistrarEstudiante(IRepositorioEstudiante repositorio, Estudiante estudiante) {
        this.repositorio = repositorio;
        this.estudiante = new Estudiante(estudiante);
    }

    @Override
    public boolean ejecutar() throws Exception {
        if (repositorio.existe(estudiante.getId())) {
            throw new Exception("Ya existe un estudiante con el ID " + estudiante.getId() + ".");
        }
        repositorio.guardar(new Estudiante(estudiante));
        return true;
    }

    @Override
    public void deshacer() throws Exception {
        repositorio.eliminar(estudiante.getId());
    }

    @Override
    public String getDescripcion() {
        return "Registrar estudiante [" + estudiante.getId() + " - " + estudiante.getNombreCompleto() + "]";
    }
}
