package presentacion.reportes;

import modelo.Estudiante;
import java.util.List;

/**
 * PATRON BRIDGE - Abstraccion refinada: reporte con todos los campos.
 */
public class ReporteCompleto extends ReporteEstudiantes {
    public ReporteCompleto(FormatoSalida formato) {
        super(formato);
    }

    @Override
    protected String titulo() { return "REPORTE COMPLETO DE ESTUDIANTES"; }

    @Override
    protected List<String> columnas() {
        return List.of("ID", "Nombre", "Edad", "Carrera", "Facultad");
    }

    @Override
    protected List<String> valores(Estudiante e) {
        return List.of(e.getId(), e.getNombre(), String.valueOf(e.getEdad()),
                e.getCarrera().getNombre(), e.getCarrera().getFacultad());
    }
}
