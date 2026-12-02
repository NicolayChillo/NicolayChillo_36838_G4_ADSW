package presentacion.reportes;

import modelo.Estudiante;
import java.util.List;
import java.util.Locale;

/**
 * PATRON BRIDGE - Abstraccion refinada: reporte con todos los campos
 * academicos del estudiante.
 */
public class ReporteCompleto extends ReporteEstudiantes {
    public ReporteCompleto(FormatoSalida formato) {
        super(formato);
    }

    @Override
    protected String titulo() { return "REPORTE COMPLETO DE ESTUDIANTES"; }

    @Override
    protected List<String> columnas() {
        return List.of("ID", "Apellidos", "Nombres", "Email",
                "P1", "P2", "P3", "Promedio", "Resultado", "Estado",
                "Edad", "Carrera", "Facultad");
    }

    @Override
    protected List<String> valores(Estudiante e) {
        return List.of(e.getId(), e.getApellidos(), e.getNombres(), e.getEmail(),
                formatear(e.getNotaP1()), formatear(e.getNotaP2()), formatear(e.getNotaP3()),
                e.getPromedioFormateado(), e.getResultado(), e.getNombreEstado(),
                String.valueOf(e.getEdad()), e.getCarrera().getNombre(),
                e.getCarrera().getFacultad());
    }

    private String formatear(double nota) {
        return String.format(Locale.US, "%.2f", nota);
    }
}
