package datos;

import modelo.Estudiante;
import modelo.Rol;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PATRON PROXY - Apoderado (Proxy).
 *
 * Implementa la misma interfaz que el repositorio real y controla el acceso
 * a el. Combina tres variantes del patron:
 *   1. Proxy de proteccion: verifica el ROL antes de operaciones de escritura.
 *   2. Proxy virtual: crea el repositorio real solo cuando se usa por primera vez.
 *   3. Proxy de registro: anota cada operacion en una bitacora (log).
 */
public class ProxyRepositorioEstudiante implements IRepositorioEstudiante {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private RepositorioEstudiante repositorioReal; // se crea de forma perezosa
    private Rol rol;
    private final List<String> bitacora = new ArrayList<>();

    public ProxyRepositorioEstudiante(Rol rol) {
        this.rol = rol;
    }

    // ---- Proxy virtual (inicializacion perezosa) ----
    private RepositorioEstudiante getRepositorioReal() {
        if (repositorioReal == null) {
            registrar("INIT", "Creación diferida del repositorio real");
            repositorioReal = new RepositorioEstudiante();
        }
        return repositorioReal;
    }

    // ---- Proxy de proteccion ----
    private void verificarPermisoEscritura(String operacion) {
        if (rol != Rol.ADMINISTRADOR) {
            registrar("DENEGADO", operacion + " solicitado por rol " + rol);
            throw new SecurityException("Acceso denegado: el rol " + rol
                    + " no tiene permiso para " + operacion + ".");
        }
    }

    // ---- Proxy de registro ----
    private void registrar(String accion, String detalle) {
        bitacora.add("[" + LocalTime.now().format(HORA) + "] " + String.format("%-10s", accion)
                + "| rol=" + rol + " | " + detalle);
    }

    @Override
    public void guardar(Estudiante estudiante) {
        verificarPermisoEscritura("REGISTRAR");
        getRepositorioReal().guardar(estudiante);
        registrar("GUARDAR", "ID " + estudiante.getId());
    }

    @Override
    public boolean actualizar(Estudiante estudianteActualizado) {
        verificarPermisoEscritura("ACTUALIZAR");
        boolean ok = getRepositorioReal().actualizar(estudianteActualizado);
        registrar("ACTUALIZAR", "ID " + estudianteActualizado.getId() + (ok ? " (ok)" : " (no encontrado)"));
        return ok;
    }

    @Override
    public boolean eliminar(String id) {
        verificarPermisoEscritura("ELIMINAR");
        boolean ok = getRepositorioReal().eliminar(id);
        registrar("ELIMINAR", "ID " + id + (ok ? " (ok)" : " (no encontrado)"));
        return ok;
    }

    @Override
    public List<Estudiante> listarTodos() {
        List<Estudiante> lista = getRepositorioReal().listarTodos();
        registrar("LISTAR", lista.size() + " registro(s)");
        return lista;
    }

    @Override
    public Estudiante buscarPorId(String id) {
        return getRepositorioReal().buscarPorId(id);
    }

    @Override
    public boolean existe(String id) {
        return getRepositorioReal().existe(id);
    }

    public List<String> getBitacora() {
        return Collections.unmodifiableList(bitacora);
    }

    public Rol getRol() {
        return rol;
    }

    /** Cambia el rol de la sesion actual (el repositorio real se conserva). */
    public void setRol(Rol nuevoRol) {
        registrar("ROL", "Cambio de rol " + rol + " -> " + nuevoRol);
        this.rol = nuevoRol;
    }
}
