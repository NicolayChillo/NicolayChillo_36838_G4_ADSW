package datos;

import modelo.Estudiante;
import java.util.List;

/**
 * PATRON PROXY - Sujeto (Subject).
 *
 * Interfaz comun que implementan tanto el repositorio real como el proxy.
 * Gracias a ella, la capa de logica no sabe (ni le importa) si trabaja con
 * el objeto real o con su apoderado.
 */
public interface IRepositorioEstudiante {
    void guardar(Estudiante estudiante);
    boolean actualizar(Estudiante estudianteActualizado);
    boolean eliminar(String id);
    List<Estudiante> listarTodos();
    Estudiante buscarPorId(String id);
    boolean existe(String id);
}
