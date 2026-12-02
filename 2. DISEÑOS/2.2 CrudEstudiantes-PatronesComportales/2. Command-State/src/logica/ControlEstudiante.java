package logica;

import datos.IRepositorioEstudiante;
import datos.ProxyRepositorioEstudiante;
import logica.comandos.ComandoActualizarEstudiante;
import logica.comandos.ComandoCambiarEstadoEstudiante;
import logica.comandos.ComandoEliminarEstudiante;
import logica.comandos.ComandoRegistrarEstudiante;
import logica.comandos.GestorComandos;
import modelo.Carrera;
import modelo.Estudiante;
import modelo.FabricaCarreras;
import modelo.Rol;
import modelo.estados.TransicionEstado;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Capa de logica (Controlador).
 *
 * - PROXY: trabaja contra la interfaz IRepositorioEstudiante; la instancia
 *   concreta es el ProxyRepositorioEstudiante, no el repositorio real.
 * - FLYWEIGHT: obtiene las carreras desde la FabricaCarreras, de modo que
 *   los estudiantes de una misma carrera comparten un solo objeto Carrera.
 * - COMMAND: encapsula las operaciones de escritura (registrar, actualizar,
 *   eliminar y cambiar estado) mediante GestorComandos para soportar Undo/Redo.
 * - STATE: delega en EstadoEstudiante la validación de edición y las
 *   transiciones académicas (Activo, Suspendido, Egresado, Retirado).
 *
 * Reglas de negocio de los datos del estudiante:
 *  - ID obligatorio y unico.
 *  - apellidos y nombres obligatorios.
 *  - email obligatorio con formato usuario@dominio.
 *  - notaP1, notaP2 y notaP3 obligatorias, entre 0 y 20.
 *  - promedio y resultado son calculados por el modelo (no editables).
 */
public class ControlEstudiante {
    /**
     * Formato de correo usuario@dominio. Acepta un dominio simple
     * (usuario@dominio) o con subdominios (usuario@dominio.com).
     */
    private static final Pattern PATRON_EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*$");

    private final IRepositorioEstudiante repositorio;
    private final GestorComandos gestorComandos = new GestorComandos();

    public ControlEstudiante(Rol rol) {
        this.repositorio = new ProxyRepositorioEstudiante(rol);
    }

    /**
     * Constructor de compatibilidad con la version MVC + Repositorio (2.0).
     * Si no se indica rol, se asume ADMINISTRADOR.
     */
    public ControlEstudiante() {
        this(Rol.ADMINISTRADOR);
    }

    // RF-05: Validacion de datos obligatorios y reglas de formato
    public void validarDatos(String id, String apellidos, String nombres, String email,
                             double notaP1, double notaP2, double notaP3, int edad) throws Exception {
        if (id == null || id.trim().isEmpty()) {
            throw new Exception("El ID es obligatorio.");
        }
        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new Exception("Los apellidos son obligatorios.");
        }
        if (nombres == null || nombres.trim().isEmpty()) {
            throw new Exception("Los nombres son obligatorios.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new Exception("El email es obligatorio.");
        }
        if (!PATRON_EMAIL.matcher(email.trim()).matches()) {
            throw new Exception("El email debe tener un formato válido (usuario@dominio).");
        }
        validarNota("nota P1", notaP1);
        validarNota("nota P2", notaP2);
        validarNota("nota P3", notaP3);
        if (edad <= 0 || edad > 120) {
            throw new Exception("La Edad debe ser un número válido.");
        }
    }

    private void validarNota(String nombre, double nota) throws Exception {
        if (Double.isNaN(nota) || Double.isInfinite(nota)
                || nota < Estudiante.NOTA_MINIMA || nota > Estudiante.NOTA_MAXIMA) {
            throw new Exception("La " + nombre + " debe estar entre 0 y 20.");
        }
    }

    // RF-01 (via Command)
    public void agregarEstudiante(String id, String apellidos, String nombres, String email,
                                  double notaP1, double notaP2, double notaP3,
                                  int edad, String codigoCarrera) throws Exception {
        validarDatos(id, apellidos, nombres, email, notaP1, notaP2, notaP3, edad);
        id = id.trim();
        apellidos = apellidos.trim();
        nombres = nombres.trim();
        email = email.trim();
        if (repositorio.existe(id)) {
            throw new Exception("Ya existe un estudiante con el ID " + id + ".");
        }
        Carrera carrera = FabricaCarreras.obtenerCarrera(codigoCarrera); // Flyweight compartido
        Estudiante nuevo = new Estudiante(id, apellidos, nombres, email,
                notaP1, notaP2, notaP3, edad, carrera);
        gestorComandos.ejecutar(new ComandoRegistrarEstudiante(repositorio, nuevo));
    }

    // RF-02 (via Command + validación State)
    public boolean actualizarEstudiante(String id, String apellidos, String nombres, String email,
                                        double notaP1, double notaP2, double notaP3,
                                        int edad, String codigoCarrera) throws Exception {
        validarDatos(id, apellidos, nombres, email, notaP1, notaP2, notaP3, edad);
        id = id.trim();
        Estudiante anterior = repositorio.buscarPorId(id);
        if (anterior == null) {
            return false;
        }
        apellidos = apellidos.trim();
        nombres = nombres.trim();
        email = email.trim();
        Carrera carrera = FabricaCarreras.obtenerCarrera(codigoCarrera);
        Estudiante actualizado = new Estudiante(id, apellidos, nombres, email,
                notaP1, notaP2, notaP3, edad, carrera, anterior.getEstado());
        return gestorComandos.ejecutar(
                new ComandoActualizarEstudiante(repositorio, anterior, actualizado));
    }

    // RF-03 (via Command)
    public boolean eliminarEstudiante(String id) throws Exception {
        if (id == null || id.trim().isEmpty()) {
            throw new Exception("Debe especificar un ID para eliminar.");
        }
        String idLimpio = id.trim();
        Estudiante actual = repositorio.buscarPorId(idLimpio);
        if (actual == null) {
            return false;
        }
        return gestorComandos.ejecutar(new ComandoEliminarEstudiante(repositorio, actual));
    }

    // Patrón State + Command: transición de estado académico
    public String cambiarEstadoEstudiante(String id, TransicionEstado transicion) throws Exception {
        if (id == null || id.trim().isEmpty()) {
            throw new Exception("Debe especificar un ID para cambiar el estado.");
        }
        if (transicion == null) {
            throw new Exception("Debe indicar una transición de estado válida.");
        }
        String idLimpio = id.trim();
        Estudiante actual = repositorio.buscarPorId(idLimpio);
        if (actual == null) {
            throw new Exception("No existe un estudiante con el ID " + idLimpio + ".");
        }
        gestorComandos.ejecutar(
                new ComandoCambiarEstadoEstudiante(repositorio, actual, transicion));
        Estudiante actualizado = repositorio.buscarPorId(idLimpio);
        return actualizado != null ? actualizado.getNombreEstado() : actual.getNombreEstado();
    }

    // RF-04
    public List<Estudiante> listarTodos() {
        return repositorio.listarTodos();
    }

    public Estudiante buscarPorId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return repositorio.buscarPorId(id.trim());
    }

    // Operaciones del patrón Command (Undo / Redo / Historial)
    public String deshacer() throws Exception {
        return gestorComandos.deshacer();
    }

    public String rehacer() throws Exception {
        return gestorComandos.rehacer();
    }

    public boolean puedeDeshacer() {
        return gestorComandos.puedeDeshacer();
    }

    public boolean puedeRehacer() {
        return gestorComandos.puedeRehacer();
    }

    public String getDescripcionDeshacer() {
        return gestorComandos.getDescripcionDeshacer();
    }

    public String getDescripcionRehacer() {
        return gestorComandos.getDescripcionRehacer();
    }

    public int getTotalDeshacer() {
        return gestorComandos.getTotalDeshacer();
    }

    public int getTotalRehacer() {
        return gestorComandos.getTotalRehacer();
    }

    public List<String> obtenerHistorialComandos() {
        return gestorComandos.getHistorial();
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
