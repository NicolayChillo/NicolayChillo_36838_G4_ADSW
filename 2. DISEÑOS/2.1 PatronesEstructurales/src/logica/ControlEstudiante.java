package logica;

import datos.IRepositorioEstudiante;
import datos.ProxyRepositorioEstudiante;
import modelo.Carrera;
import modelo.Estudiante;
import modelo.FabricaCarreras;
import modelo.Rol;
import java.util.List;

/**
 * Capa de logica (Controlador).
 *
 * - PROXY: trabaja contra la interfaz IRepositorioEstudiante; la instancia
 *   concreta es el ProxyRepositorioEstudiante, no el repositorio real.
 * - FLYWEIGHT: obtiene las carreras desde la FabricaCarreras, de modo que
 *   los estudiantes de una misma carrera comparten un solo objeto Carrera.
 */
public class ControlEstudiante {
    private final IRepositorioEstudiante repositorio;

    public ControlEstudiante(Rol rol) {
        this.repositorio = new ProxyRepositorioEstudiante(rol);
    }

    // RF-05: Validacion de datos obligatorios
    public void validarDatos(String id, String nombre, int edad) throws Exception {
        if (id == null || id.trim().isEmpty()) {
            throw new Exception("El ID es obligatorio.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("El Nombre no puede estar vacío.");
        }
        if (edad <= 0 || edad > 120) {
            throw new Exception("La Edad debe ser un número válido.");
        }
    }

    // RF-01
    public void agregarEstudiante(String id, String nombre, int edad, String codigoCarrera) throws Exception {
        validarDatos(id, nombre, edad);
        if (repositorio.existe(id)) {
            throw new Exception("Ya existe un estudiante con el ID " + id + ".");
        }
        Carrera carrera = FabricaCarreras.obtenerCarrera(codigoCarrera); // Flyweight compartido
        repositorio.guardar(new Estudiante(id, nombre, edad, carrera));
    }

    // RF-02
    public boolean actualizarEstudiante(String id, String nombre, int edad, String codigoCarrera) throws Exception {
        validarDatos(id, nombre, edad);
        Carrera carrera = FabricaCarreras.obtenerCarrera(codigoCarrera);
        return repositorio.actualizar(new Estudiante(id, nombre, edad, carrera));
    }

    // RF-03
    public boolean eliminarEstudiante(String id) throws Exception {
        if (id == null || id.trim().isEmpty()) {
            throw new Exception("Debe especificar un ID para eliminar.");
        }
        return repositorio.eliminar(id);
    }

    // RF-04
    public List<Estudiante> listarTodos() {
        return repositorio.listarTodos();
    }

    // Bitacora registrada por el Proxy
    public List<String> obtenerBitacora() {
        return ((ProxyRepositorioEstudiante) repositorio).getBitacora();
    }

    public Rol getRol() {
        return ((ProxyRepositorioEstudiante) repositorio).getRol();
    }

    public void cambiarRol(Rol rol) {
        ((ProxyRepositorioEstudiante) repositorio).setRol(rol);
    }
}
