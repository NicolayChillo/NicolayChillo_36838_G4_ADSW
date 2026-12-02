package logica;

import datos.IRepositorioEstudiante;
import datos.ProxyRepositorioEstudiante;
import modelo.Carrera;
import modelo.Estudiante;
import modelo.FabricaCarreras;
import modelo.Rol;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Capa de logica (Controlador).
 *
 * - PROXY: trabaja contra la interfaz IRepositorioEstudiante; la instancia
 *   concreta es el ProxyRepositorioEstudiante, no el repositorio real.
 * - FLYWEIGHT: obtiene las carreras desde la FabricaCarreras, de modo que
 *   los estudiantes de una misma carrera comparten un solo objeto Carrera.
 * - OBSERVER: actua como Sujeto (Observable). Notifica a sus observadores
 *   despues de cada operacion CRUD exitosa.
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
    private final List<ObservadorEstudiante> observadores = new ArrayList<>();

    public ControlEstudiante(Rol rol) {
        this.repositorio = new ProxyRepositorioEstudiante(rol);
        // PATRON OBSERVER: observadores registrados por defecto.
        agregarObservador(new ObservadorLogConsola());
        agregarObservador(new ObservadorEstadisticas());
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

    // RF-01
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
        repositorio.guardar(nuevo);
        notificarObservadores(ObservadorEstudiante.REGISTRADO, nuevo);
    }

    // RF-02
    public boolean actualizarEstudiante(String id, String apellidos, String nombres, String email,
                                        double notaP1, double notaP2, double notaP3,
                                        int edad, String codigoCarrera) throws Exception {
        validarDatos(id, apellidos, nombres, email, notaP1, notaP2, notaP3, edad);
        id = id.trim();
        apellidos = apellidos.trim();
        nombres = nombres.trim();
        email = email.trim();
        Carrera carrera = FabricaCarreras.obtenerCarrera(codigoCarrera);
        Estudiante actualizado = new Estudiante(id, apellidos, nombres, email,
                notaP1, notaP2, notaP3, edad, carrera);
        boolean ok = repositorio.actualizar(actualizado);
        if (ok) {
            notificarObservadores(ObservadorEstudiante.ACTUALIZADO, actualizado);
        }
        return ok;
    }

    // RF-03
    public boolean eliminarEstudiante(String id) throws Exception {
        if (id == null || id.trim().isEmpty()) {
            throw new Exception("Debe especificar un ID para eliminar.");
        }
        String idLimpio = id.trim();
        Estudiante eliminado = repositorio.listarTodos().stream()
                .filter(e -> e.getId().equals(idLimpio))
                .findFirst()
                .orElse(null);
        boolean ok = repositorio.eliminar(idLimpio);
        if (ok) {
            notificarObservadores(ObservadorEstudiante.ELIMINADO, eliminado);
        }
        return ok;
    }

    // PATRON OBSERVER - Metodos del Sujeto (Observable)
    public void agregarObservador(ObservadorEstudiante observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void eliminarObservador(ObservadorEstudiante observador) {
        observadores.remove(observador);
    }

    public void notificarObservadores(String evento, Estudiante estudiante) {
        for (ObservadorEstudiante observador : new ArrayList<>(observadores)) {
            try {
                observador.actualizar(evento, estudiante);
            } catch (RuntimeException ex) {
                System.err.println("[OBSERVER] Error en "
                        + observador.getClass().getSimpleName() + ": " + ex.getMessage());
            }
        }
    }

    public List<ObservadorEstudiante> getObservadores() {
        return List.copyOf(observadores);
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
