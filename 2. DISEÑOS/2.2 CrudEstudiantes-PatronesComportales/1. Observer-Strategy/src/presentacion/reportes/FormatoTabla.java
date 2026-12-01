package presentacion.reportes;

import java.util.ArrayList;
import java.util.List;

/**
 * PATRON BRIDGE - Implementador concreto: tabla de texto para consola.
 * Ajusta el ancho de cada columna al dato mas largo.
 */
public class FormatoTabla implements FormatoSalida {
    private String titulo;
    private List<String> columnas;
    private final List<List<String>> filas = new ArrayList<>();

    @Override
    public void iniciar(String titulo, List<String> columnas) {
        this.titulo = titulo;
        this.columnas = columnas;
        this.filas.clear();
    }

    @Override
    public void agregarFila(List<String> valores) {
        filas.add(valores);
    }

    @Override
    public String finalizar(int totalRegistros) {
        int[] ancho = new int[columnas.size()];
        for (int i = 0; i < ancho.length; i++) {
            ancho[i] = columnas.get(i).length();
            for (List<String> f : filas) ancho[i] = Math.max(ancho[i], f.get(i).length());
        }
        StringBuilder sep = new StringBuilder();
        for (int a : ancho) sep.append("+").append("-".repeat(a + 2));
        sep.append("+");

        StringBuilder sb = new StringBuilder(titulo).append("\n").append(sep).append("\n");
        sb.append(linea(columnas, ancho)).append("\n").append(sep).append("\n");
        for (List<String> f : filas) sb.append(linea(f, ancho)).append("\n");
        sb.append(sep).append("\nTotal: ").append(totalRegistros).append(" registro(s)");
        return sb.toString();
    }

    private String linea(List<String> valores, int[] ancho) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ancho.length; i++) {
            sb.append("| ").append(String.format("%-" + ancho[i] + "s", valores.get(i))).append(" ");
        }
        return sb.append("|").toString();
    }

    @Override
    public String nombre() { return "TABLA"; }
}
