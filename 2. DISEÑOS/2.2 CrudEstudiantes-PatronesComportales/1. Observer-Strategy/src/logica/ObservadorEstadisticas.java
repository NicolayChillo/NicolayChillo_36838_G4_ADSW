package logica;

import modelo.Estudiante;

/**
 * PATRON OBSERVER - Observador concreto: acumula estadisticas en memoria.
 *
 * Cuenta cuantos estudiantes aprobados y no aprobados se registran o
 * actualizan. No modifica la GUI.
 */
public class ObservadorEstadisticas implements ObservadorEstudiante {
    private int aprobadosRegistrados;
    private int noAprobadosRegistrados;
    private int aprobadosActualizados;
    private int noAprobadosActualizados;

    @Override
    public void actualizar(String evento, Estudiante estudiante) {
        if (estudiante == null) {
            return;
        }

        boolean aprobado = Estudiante.RESULTADO_APROBADO.equals(estudiante.getResultado());

        if (REGISTRADO.equals(evento)) {
            if (aprobado) {
                aprobadosRegistrados++;
            } else {
                noAprobadosRegistrados++;
            }
        } else if (ACTUALIZADO.equals(evento)) {
            if (aprobado) {
                aprobadosActualizados++;
            } else {
                noAprobadosActualizados++;
            }
        } else {
            // Las eliminaciones no forman parte del conteo solicitado.
            return;
        }

        System.out.println("[OBSERVER][ESTADÍSTICAS] " + resumen());
    }

    public int getAprobadosRegistrados() { return aprobadosRegistrados; }
    public int getNoAprobadosRegistrados() { return noAprobadosRegistrados; }
    public int getAprobadosActualizados() { return aprobadosActualizados; }
    public int getNoAprobadosActualizados() { return noAprobadosActualizados; }

    public int getTotalAprobados() {
        return aprobadosRegistrados + aprobadosActualizados;
    }

    public int getTotalNoAprobados() {
        return noAprobadosRegistrados + noAprobadosActualizados;
    }

    public String resumen() {
        return String.format(
                "Aprobados: registrados=%d, actualizados=%d | "
                + "No aprobados: registrados=%d, actualizados=%d",
                aprobadosRegistrados, aprobadosActualizados,
                noAprobadosRegistrados, noAprobadosActualizados);
    }
}
