package logica;

import modelo.Estudiante;

/**
 * PATRON OBSERVER - Observador concreto: registra cada evento en la consola.
 *
 * No modifica la GUI; su unica salida es System.out.
 */
public class ObservadorLogConsola implements ObservadorEstudiante {

    @Override
    public void actualizar(String evento, Estudiante estudiante) {
        if (estudiante == null) {
            System.out.println("[OBSERVER] " + evento + ": (estudiante no disponible)");
            return;
        }
        System.out.printf("[OBSERVER] %s: ID=%s | %s | Promedio=%s | Resultado=%s%n",
                evento,
                estudiante.getId(),
                estudiante.getNombreCompleto(),
                estudiante.getPromedioFormateado(),
                estudiante.getResultado());
    }
}
