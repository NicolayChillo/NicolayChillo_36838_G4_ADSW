package modelo.estados;

import modelo.Estudiante;

/**
 * Clase base abstracta para los estados concretos del estudiante.
 * Centraliza el rechazo de transiciones no permitidas para evitar duplicación.
 */
public abstract class EstadoBaseEstudiante implements EstadoEstudiante {

    protected IllegalStateException transicionInvalida(String accion) {
        return new IllegalStateException(
                "Operación no permitida: no se puede " + accion
                        + " a un estudiante en estado '" + getNombre() + "'.");
    }

    @Override
    public void activar(Estudiante estudiante) {
        throw transicionInvalida("activar");
    }

    @Override
    public void suspender(Estudiante estudiante) {
        throw transicionInvalida("suspender");
    }

    @Override
    public void graduar(Estudiante estudiante) {
        throw transicionInvalida("graduar");
    }

    @Override
    public void retirar(Estudiante estudiante) {
        throw transicionInvalida("retirar");
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
