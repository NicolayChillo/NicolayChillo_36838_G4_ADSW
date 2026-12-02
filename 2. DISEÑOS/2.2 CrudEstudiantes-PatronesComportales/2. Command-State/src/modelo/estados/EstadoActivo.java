package modelo.estados;

import modelo.Estudiante;

/**
 * PATRÓN STATE - Estado Concreto: Activo.
 *
 * El estudiante está cursando normalmente: permite editar sus datos y notas,
 * y puede pasar a Suspendido, Egresado (si su promedio >= 14.00) o Retirado.
 */
public class EstadoActivo extends EstadoBaseEstudiante {

    @Override
    public String getNombre() {
        return "Activo";
    }

    @Override
    public String getDescripcion() {
        return "Matrícula vigente; permite actualizar datos y registrar notas.";
    }

    @Override
    public boolean puedeEditarDatos() {
        return true;
    }

    @Override
    public void suspender(Estudiante estudiante) {
        estudiante.setEstado(new EstadoSuspendido());
    }

    @Override
    public void graduar(Estudiante estudiante) {
        if (estudiante.getPromedio() < Estudiante.NOTA_APROBACION) {
            throw new IllegalStateException(
                    "No se puede graduar a " + estudiante.getNombreCompleto()
                            + ": su promedio (" + estudiante.getPromedioFormateado()
                            + ") es inferior a " + Estudiante.NOTA_APROBACION + ".");
        }
        estudiante.setEstado(new EstadoEgresado());
    }

    @Override
    public void retirar(Estudiante estudiante) {
        estudiante.setEstado(new EstadoRetirado());
    }
}
