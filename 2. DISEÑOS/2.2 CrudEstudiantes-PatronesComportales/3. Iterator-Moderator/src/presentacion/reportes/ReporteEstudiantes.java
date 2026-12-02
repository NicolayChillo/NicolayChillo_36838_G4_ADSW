package presentacion.reportes;

import logica.iterador.IteradorEstudiante;
import logica.iterador.IteradorListaEstudiantes;
import modelo.Estudiante;
import java.util.List;

/**
 * PATRON BRIDGE - Abstraccion (Abstraction).
 *
 * Define QUE informacion contiene un reporte. Mantiene una referencia (el
 * "puente") hacia un FormatoSalida, que define COMO se presenta. El formato
 * puede cambiarse en tiempo de ejecucion sin modificar los reportes.
 *
 * PATRON ITERATOR - El reporte recorre los estudiantes con IteradorEstudiante,
 * sin conocer si vienen de una lista, de una base de datos o de un filtro.
 */
public abstract class ReporteEstudiantes {
    protected FormatoSalida formato; // <- el puente

    protected ReporteEstudiantes(FormatoSalida formato) {
        this.formato = formato;
    }

    public void setFormato(FormatoSalida formato) {
        this.formato = formato;
    }

    /**
     * Genera el reporte a partir de un iterador de estudiantes.
     *
     * El algoritmo del reporte solo usa tieneSiguiente()/siguiente(); esto es
     * exactamente la independencia que busca Iterator.
     */
    public String generar(IteradorEstudiante iterador) {
        formato.iniciar(titulo() + " [" + formato.nombre() + "]", columnas());
        int total = 0;
        while (iterador.tieneSiguiente()) {
            Estudiante e = iterador.siguiente();
            if (incluir(e)) {
                formato.agregarFila(valores(e));
                total++;
            }
        }
        return formato.finalizar(total);
    }

    /**
     * Sobrecarga de compatibilidad: envuelve la lista en un iterador concreto.
     * El codigo nuevo debe preferir generar(IteradorEstudiante).
     */
    public String generar(List<Estudiante> estudiantes) {
        return generar(new IteradorListaEstudiantes(estudiantes));
    }

    protected boolean incluir(Estudiante e) { return true; }

    protected abstract String titulo();
    protected abstract List<String> columnas();
    protected abstract List<String> valores(Estudiante e);
}
