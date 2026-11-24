package presentacion.reportes;

import java.util.List;

/**
 * PATRON BRIDGE - Implementador concreto: valores separados por punto y coma.
 */
public class FormatoCSV implements FormatoSalida {
    private StringBuilder sb;

    @Override
    public void iniciar(String titulo, List<String> columnas) {
        sb = new StringBuilder("# ").append(titulo).append("\n").append(String.join(";", columnas));
    }

    @Override
    public void agregarFila(List<String> valores) {
        sb.append("\n").append(String.join(";", valores));
    }

    @Override
    public String finalizar(int totalRegistros) {
        return sb.append("\n# total=").append(totalRegistros).toString();
    }

    @Override
    public String nombre() { return "CSV"; }
}
