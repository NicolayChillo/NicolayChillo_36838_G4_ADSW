package modelo.estados;

import modelo.Estudiante;

/**
 * Catálogo de transiciones disponibles sobre el estado de un estudiante.
 */
public enum TransicionEstado {
    ACTIVAR("Activar / Reactivar"),
    SUSPENDER("Suspender"),
    GRADUAR("Graduar (Egresado)"),
    RETIRAR("Retirar");

    private final String etiqueta;

    TransicionEstado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public void aplicar(Estudiante estudiante) {
        switch (this) {
            case ACTIVAR:   estudiante.activar();   break;
            case SUSPENDER: estudiante.suspender(); break;
            case GRADUAR:   estudiante.graduar();   break;
            case RETIRAR:   estudiante.retirar();   break;
        }
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
