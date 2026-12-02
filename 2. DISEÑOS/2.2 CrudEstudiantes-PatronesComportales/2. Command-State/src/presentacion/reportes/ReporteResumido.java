package presentacion.reportes;

import modelo.Estudiante;
import java.util.List;

/**
 * PATRON BRIDGE - Abstraccion refinada: reporte resumido con los datos
 * principales y el resultado academico del estudiante.
 */
public class ReporteResumido extends ReporteEstudiantes {
    public ReporteResumido(FormatoSalida formato) {
        super(formato);
    }

    @Override
    protected String titulo() { return "REPORTE RESUMIDO DE ESTUDIANTES"; }

    @Override
    protected List<String> columnas() {
        return List.of("ID", "Apellidos", "Nombres", "Promedio", "Resultado", "Estado", "Carrera");
    }

    @Override
    protected List<String> valores(Estudiante e) {
        return List.of(e.getId(), e.getApellidos(), e.getNombres(),
                e.getPromedioFormateado(), e.getResultado(), e.getNombreEstado(),
                e.getCarrera().getCodigo());
    }
}
