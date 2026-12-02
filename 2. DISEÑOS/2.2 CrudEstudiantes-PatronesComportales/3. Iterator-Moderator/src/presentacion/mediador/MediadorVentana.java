package presentacion.mediador;

import logica.ControlEstudiante;
import logica.iterador.IteradorEstudiante;
import modelo.Estudiante;
import modelo.Rol;
import presentacion.PanelBitacora;
import presentacion.PanelFlyweight;
import presentacion.VentanaLogin;

import javax.swing.*;
import java.awt.*;

/**
 * PATRON MEDIATOR (MODERATOR) - Mediador concreto.
 *
 * Centraliza TODA la interaccion del CRUD. Los colegas (formulario y tabla)
 * solo publican eventos; este mediador decide:
 *
 *   · que operacion ejecutar en ControlEstudiante,
 *   · que mensaje mostrar en la barra de estado,
 *   · cuando limpiar el formulario,
 *   · cuando refrescar la tabla (usando un Iterator),
 *   · cuando actualizar la bitacora del Proxy y el panel Flyweight,
 *   · cuando cambiar el rol de sesion.
 *
 * Gracias a esto, FormularioEstudiantes y TablaEstudiantes no se conocen
 * entre si ni conocen a los paneles de patrones. Ese es exactamente el
 * beneficio del patron Mediator: acoplamiento debil y un unico punto de
 * coordinacion.
 */
public class MediadorVentana implements MediadorCrud {

    private static final Color VERDE = new Color(76, 175, 80);
    private static final Color ROJO = new Color(239, 83, 80);
    private static final Color AMBAR = new Color(255, 152, 0);
    private static final Color MORADO = new Color(171, 71, 188);

    private final ControlEstudiante control;
    private final FormularioEstudiantes formulario;
    private final TablaEstudiantes tabla;
    private final PanelBitacora panelBitacora;
    private final PanelFlyweight panelFlyweight;
    private final JFrame ventana;
    private final EstadoVista estadoVista;

    public MediadorVentana(ControlEstudiante control,
                           FormularioEstudiantes formulario,
                           TablaEstudiantes tabla,
                           PanelBitacora panelBitacora,
                           PanelFlyweight panelFlyweight,
                           JFrame ventana,
                           EstadoVista estadoVista) {
        this.control = control;
        this.formulario = formulario;
        this.tabla = tabla;
        this.panelBitacora = panelBitacora;
        this.panelFlyweight = panelFlyweight;
        this.ventana = ventana;
        this.estadoVista = estadoVista;

        // Registro de colegas: a partir de aqui solo hablan con el mediador.
        formulario.setMediador(this);
        tabla.setMediador(this);
    }

    /** Carga inicial de la vista coordinada. */
    public void inicializar() {
        refrescarTodo();
    }

    @Override
    public void notificar(ComponenteCrud origen, EventoCrud evento, Object datos) {
        if (evento == null) {
            return;
        }
        switch (evento) {
            case REGISTRAR          -> ejecutarRegistro();
            case ACTUALIZAR         -> ejecutarActualizacion();
            case ELIMINAR           -> ejecutarEliminacion();
            case LIMPIAR            -> limpiarFormulario();
            case SELECCIONAR        -> cargarSeleccion(datos);
            case FILTRAR            -> refrescarTabla();
            case CAMBIAR_ROL        -> cambiarRol();
            case REFRESCAR_BITACORA -> panelBitacora.refrescar();
            case REFRESCAR_FLYWEIGHT-> panelFlyweight.actualizar();
            case REFRESCAR_TODO     -> refrescarTodo();
        }
    }

    // ------------------------------------------------------------------
    // Operaciones CRUD coordinadas
    // ------------------------------------------------------------------

    private void ejecutarRegistro() {
        try {
            DatosFormulario d = formulario.leerDatos();
            control.agregarEstudiante(d.id(), d.apellidos(), d.nombres(), d.email(),
                    d.notaP1(), d.notaP2(), d.notaP3(), d.edad(), d.carrera());
            estadoVista.mostrarEstado(
                    "✅ [RF-01] Estudiante '" + d.nombres() + " " + d.apellidos()
                            + "' registrado con éxito.", VERDE);
            formulario.limpiar();
            tabla.limpiarSeleccion();
            refrescarTodo();
        } catch (SecurityException ex) {
            mostrarErrorProxy(ex);
        } catch (Exception ex) {
            mostrarErrorValidacion(ex);
        }
    }

    private void ejecutarActualizacion() {
        try {
            DatosFormulario d = formulario.leerDatos();
            if (control.actualizarEstudiante(d.id(), d.apellidos(), d.nombres(), d.email(),
                    d.notaP1(), d.notaP2(), d.notaP3(), d.edad(), d.carrera())) {
                estadoVista.mostrarEstado("✅ [RF-02] Estudiante ID=" + d.id()
                        + " actualizado (ID preservado).", VERDE);
                formulario.limpiar();
                tabla.limpiarSeleccion();
                refrescarTodo();
            } else {
                estadoVista.mostrarEstado("⚠ No existe un estudiante con ID: " + d.id(), AMBAR);
                JOptionPane.showMessageDialog(ventana,
                        "No se encontró el estudiante con ID: " + d.id(),
                        "No Encontrado", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SecurityException ex) {
            mostrarErrorProxy(ex);
        } catch (Exception ex) {
            mostrarErrorValidacion(ex);
        }
    }

    private void ejecutarEliminacion() {
        String id = formulario.getId();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(ventana,
                    "Seleccione o ingrese el ID a eliminar.",
                    "ID Requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!estadoVista.confirmar(
                "¿Está seguro de eliminar al estudiante con ID: " + id + "?",
                "Confirmar Eliminación")) {
            return;
        }
        try {
            if (control.eliminarEstudiante(id)) {
                estadoVista.mostrarEstado("✅ [RF-03] Estudiante ID=" + id + " eliminado.", VERDE);
                formulario.limpiar();
                tabla.limpiarSeleccion();
                refrescarTodo();
            } else {
                estadoVista.mostrarEstado("⚠ No existe el estudiante con ID: " + id, AMBAR);
            }
        } catch (SecurityException ex) {
            mostrarErrorProxy(ex);
        } catch (Exception ex) {
            estadoVista.mostrarEstado("⚠ " + ex.getMessage(), AMBAR);
        }
    }

    private void limpiarFormulario() {
        formulario.limpiar();
        tabla.limpiarSeleccion();
        estadoVista.mostrarEstado(" Formulario limpio.", AMBAR);
    }

    /** El colega Tabla envia el Estudiante; el mediador lo entrega al Formulario. */
    private void cargarSeleccion(Object datos) {
        if (datos instanceof Estudiante e) {
            formulario.cargar(e);
            estadoVista.mostrarEstado(" Estudiante seleccionado: ID=" + e.getId(), AMBAR);
        }
    }

    // ------------------------------------------------------------------
    // Sincronizacion de la vista (el mediador conoce a todos los colegas)
    // ------------------------------------------------------------------

    private void refrescarTodo() {
        refrescarTabla();
        panelFlyweight.actualizar();
        panelBitacora.refrescar();
    }

    /**
     * Elige el iterador concreto segun los filtros de la tabla.
     * La tabla no decide nada: solo recibe y consume el iterador.
     */
    private void refrescarTabla() {
        String busqueda = tabla.getBusqueda();
        String carrera = tabla.getCarreraFiltro();

        IteradorEstudiante iterador;
        if (!busqueda.isEmpty()) {
            iterador = control.iteradorBusqueda(busqueda);
        } else if (carrera != null) {
            iterador = control.iteradorPorCarrera(carrera);
        } else {
            iterador = switch (tabla.getFiltro()) {
                case APROBADOS    -> control.iteradorAprobados();
                case NO_APROBADOS -> control.iteradorNoAprobados();
                default           -> control.iteradorTodos();
            };
        }
        tabla.mostrar(iterador);
    }

    private void cambiarRol() {
        VentanaLogin login = new VentanaLogin(ventana);
        login.setVisible(true);
        Rol nuevoRol = login.getRolSeleccionado();
        if (nuevoRol == null) {
            return;
        }
        control.cambiarRol(nuevoRol);
        estadoVista.actualizarSesion(nuevoRol);
        estadoVista.mostrarEstado("🔄 [PROXY] Rol de sesión cambiado a: " + nuevoRol, MORADO);
        panelBitacora.refrescar();
    }

    private void mostrarErrorProxy(SecurityException ex) {
        estadoVista.mostrarEstado("🛡 [PROXY] " + ex.getMessage(), ROJO);
        JOptionPane.showMessageDialog(ventana, ex.getMessage(),
                "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarErrorValidacion(Exception ex) {
        estadoVista.mostrarEstado("⚠ [VALIDACIÓN] " + ex.getMessage(), AMBAR);
        JOptionPane.showMessageDialog(ventana, ex.getMessage(),
                "Error de Validación", JOptionPane.ERROR_MESSAGE);
    }
}
