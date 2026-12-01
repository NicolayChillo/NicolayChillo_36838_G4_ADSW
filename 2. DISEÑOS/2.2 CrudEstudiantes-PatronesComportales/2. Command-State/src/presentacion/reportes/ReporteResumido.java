package presentacion.reportes;

import modelo.Estudiante;
import java.util.List;

/**
 * PATRON BRIDGE - Abstraccion refinada: reporte resumido (ID, nombre y
 * codigo de carrera).
 */
public class ReporteResumido extends ReporteEstudiantes {
    public ReporteResumido(FormatoSalida formato) {
        super(formato);
    }

    @Override
    protected String titulo() { return "REPORTE RESUMIDO DE ESTUDIANTES"; }

    @Override
    protected List<String> columnas() {
        return List.of("ID", "Nombre", "Carrera");
    }

    @Override
    protected List<String> valores(Estudiante e) {
        return List.of(e.getId(), e.getNombre(), e.getCarrera().getCodigo());
    }
}
