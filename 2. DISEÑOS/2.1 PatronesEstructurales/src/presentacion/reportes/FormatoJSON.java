package presentacion.reportes;

import java.util.List;

/**
 * PATRON BRIDGE - Implementador concreto: formato JSON.
 */
public class FormatoJSON implements FormatoSalida {
    private StringBuilder sb;
    private List<String> columnas;
    private boolean primera;

    @Override
    public void iniciar(String titulo, List<String> columnas) {
        this.columnas = columnas;
        this.primera = true;
        sb = new StringBuilder("{\n  \"reporte\": \"").append(titulo).append("\",\n  \"datos\": [");
    }

    @Override
    public void agregarFila(List<String> valores) {
        sb.append(primera ? "\n" : ",\n").append("    {");
        primera = false;
        for (int i = 0; i < valores.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append("\"").append(columnas.get(i).toLowerCase()).append("\": \"")
              .append(valores.get(i).replace("\"", "\\\"")).append("\"");
        }
        sb.append("}");
    }

    @Override
    public String finalizar(int totalRegistros) {
        return sb.append("\n  ],\n  \"total\": ").append(totalRegistros).append("\n}").toString();
    }

    @Override
    public String nombre() { return "JSON"; }
}
