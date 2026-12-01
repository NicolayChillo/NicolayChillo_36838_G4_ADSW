package presentacion.reportes;

import java.util.List;

/**
 * PATRON BRIDGE - Implementador (Implementor).
 *
 * Define las operaciones primitivas para construir un reporte en un formato
 * concreto. La jerarquia de reportes (abstraccion) solo conoce esta interfaz,
 * por lo que reportes y formatos pueden crecer de forma independiente.
 */
public interface FormatoSalida {
    void iniciar(String titulo, List<String> columnas);
    void agregarFila(List<String> valores);
    String finalizar(int totalRegistros);
    String nombre();
}
