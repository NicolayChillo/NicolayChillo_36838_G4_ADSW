package modelo.estados;

import modelo.Estudiante;

/**
 * PATRÓN STATE - Estado Concreto: Suspendido.
 *
 * Bloquea la modificación de datos y notas hasta que el estudiante sea
 * reactivado o pase a estado Retirado.
 */
public class EstadoSuspendido extends EstadoBaseEstudiante {

    @Override
    public String getNombre() {
        return "Suspendido";
    }

    @Override
    public String getDescripcion() {
        return "Acceso académico suspendido temporalmente; edición bloqueada.";
    }

    @Override
    public boolean puedeEditarDatos() {
        return false;
    }

    @Override
    public void activar(Estudiante estudiante) {
        estudiante.setEstado(new EstadoActivo());
    }

    @Override
    public void retirar(Estudiante estudiante) {
        estudiante.setEstado(new EstadoRetirado());
    }
}
