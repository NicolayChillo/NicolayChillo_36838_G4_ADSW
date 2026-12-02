package datos;

import modelo.Estudiante;
import java.util.ArrayList;
import java.util.List;

/**
 * PATRON PROXY - Sujeto Real (RealSubject).
 *
 * Contiene la logica real de almacenamiento en memoria. No conoce nada de
 * permisos ni de bitacora: esas responsabilidades las asume el Proxy.
 */
public class RepositorioEstudiante implements IRepositorioEstudiante {
    private final List<Estudiante> listaEstudiantes = new ArrayList<>();

    public RepositorioEstudiante() {
        System.out.println("   [RepositorioEstudiante] Repositorio real inicializado.");
    }

    @Override
    public void guardar(Estudiante estudiante) {
        listaEstudiantes.add(estudiante);
    }

    @Override
    public boolean actualizar(Estudiante estudianteActualizado) {
        for (int i = 0; i < listaEstudiantes.size(); i++) {
            if (listaEstudiantes.get(i).getId().equals(estudianteActualizado.getId())) {
                listaEstudiantes.set(i, estudianteActualizado);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean eliminar(String id) {
        return listaEstudiantes.removeIf(e -> e.getId().equals(id));
    }

    @Override
    public List<Estudiante> listarTodos() {
        return new ArrayList<>(listaEstudiantes);
    }

    @Override
    public Estudiante buscarPorId(String id) {
        for (Estudiante e : listaEstudiantes) {
            if (e.getId().equals(id)) {
                return new Estudiante(e);
            }
        }
        return null;
    }

    @Override
    public boolean existe(String id) {
        return listaEstudiantes.stream().anyMatch(e -> e.getId().equals(id));
    }
}
