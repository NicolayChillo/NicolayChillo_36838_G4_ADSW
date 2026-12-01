package presentacion.reportes;

import modelo.Estudiante;
import java.util.List;

/**
 * PATRON BRIDGE - Abstraccion (Abstraction).
 *
 * Define QUE informacion contiene un reporte. Mantiene una referencia (el
 * "puente") hacia un FormatoSalida, que define COMO se presenta. El formato
 * puede cambiarse en tiempo de ejecucion sin modificar los reportes.
 */
public abstract class ReporteEstudiantes {
    protected FormatoSalida formato; // <- el puente

    protected ReporteEstudiantes(FormatoSalida formato) {
        this.formato = formato;
    }

    public void setFormato(FormatoSalida formato) {
        this.formato = formato;
    }

    /** Metodo plantilla que usa solo las primitivas del implementador. */
    public String generar(List<Estudiante> estudiantes) {
        formato.iniciar(titulo() + " [" + formato.nombre() + "]", columnas());
        int total = 0;
        for (Estudiante e : estudiantes) {
            if (incluir(e)) {
                formato.agregarFila(valores(e));
                total++;
            }
        }
        return formato.finalizar(total);
    }

    protected boolean incluir(Estudiante e) { return true; }

    protected abstract String titulo();
    protected abstract List<String> columnas();
    protected abstract List<String> valores(Estudiante e);
}
