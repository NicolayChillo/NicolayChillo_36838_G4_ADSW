package modelo.estados;

import modelo.Estudiante;

/**
 * PATRÓN STATE - Estado Concreto: Retirado.
 *
 * El estudiante abandonó o fue retirado del periodo. Bloquea edición de datos,
 * pero permite su reingreso volviendo al estado Activo.
 */
public class EstadoRetirado extends EstadoBaseEstudiante {

    @Override
    public String getNombre() {
        return "Retirado";
    }

    @Override
    public String getDescripcion() {
        return "Matrícula retirada; solo admite reactivación para reingreso.";
    }

    @Override
    public boolean puedeEditarDatos() {
        return false;
    }

    @Override
    public void activar(Estudiante estudiante) {
        estudiante.setEstado(new EstadoActivo());
    }
}
