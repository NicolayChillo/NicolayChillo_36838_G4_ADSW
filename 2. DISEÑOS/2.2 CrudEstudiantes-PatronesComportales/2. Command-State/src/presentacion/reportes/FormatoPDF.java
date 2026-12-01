package presentacion.reportes;

import java.awt.Desktop;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * PATRÓN BRIDGE - Implementador concreto: Formato PDF.
 *
 * Genera un documento PDF estándar (PDF 1.4) en formato vectorial
 * con encabezados, tabla estructurada, cuadrícula y metadatos.
 * No requiere librerías externas para garantizar máxima portabilidad.
 */
public class FormatoPDF implements FormatoSalida {

    private String titulo;
    private List<String> columnas;
    private final List<List<String>> filas = new ArrayList<>();
    private String rutaArchivoGenerado;
    private boolean abrirAlFinalizar = true;

    public FormatoPDF() {
        this(true);
    }

    public FormatoPDF(boolean abrirAlFinalizar) {
        this.abrirAlFinalizar = abrirAlFinalizar;
    }

    @Override
    public void iniciar(String titulo, List<String> columnas) {
        this.titulo = titulo;
        this.columnas = new ArrayList<>(columnas);
        this.filas.clear();
    }

    @Override
    public void agregarFila(List<String> valores) {
        filas.add(new ArrayList<>(valores));
    }

    @Override
    public String finalizar(int totalRegistros) {
        try {
            // Carpeta de salida
            File carpeta = new File("reportes_generados");
            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String nombreLimpio = titulo.replaceAll("[^a-zA-Z0-9_\\-]", "_").toLowerCase();
            File archivo = new File(carpeta, "reporte_" + nombreLimpio + "_" + timestamp + ".pdf");

            byte[] pdfBytes = construirPDF(totalRegistros);
            try (FileOutputStream fos = new FileOutputStream(archivo)) {
                fos.write(pdfBytes);
            }

            this.rutaArchivoGenerado = archivo.getAbsolutePath();

            // Intentar abrir el PDF en el visor del sistema operativo
            if (abrirAlFinalizar && Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().open(archivo);
                } catch (Exception ignored) { }
            }

            StringBuilder sb = new StringBuilder();
            sb.append("======================================================================\n");
            sb.append("                  REPORTE EXPORTADO EXITOSAMENTE A PDF                \n");
            sb.append("======================================================================\n");
            sb.append("  Archivo generado : ").append(archivo.getName()).append("\n");
            sb.append("  Ruta completa    : ").append(archivo.getAbsolutePath()).append("\n");
            sb.append("  Total registros  : ").append(totalRegistros).append("\n");
            sb.append("  Fecha y hora     : ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
            sb.append("======================================================================\n");
            sb.append("El archivo PDF ha sido creado y abierto en su visor de documentos.\n");
            return sb.toString();

        } catch (IOException e) {
            return "Error al generar el archivo PDF: " + e.getMessage();
        }
    }

    @Override
    public String nombre() {
        return "PDF";
    }

    public String getRutaArchivoGenerado() {
        return rutaArchivoGenerado;
    }

    // ── Motor generador de PDF 1.4 estándar en memoria ───────────────────
    private byte[] construirPDF(int totalRegistros) throws IOException {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();

        // Dimensiones carta (Letter: 612 x 792 pt)
        final float anchoPagina = 612f;
        final float altoPagina  = 792f;
        final float margen      = 40f;
        final float anchoUtil   = anchoPagina - (margen * 2);

        // Contenido gráfico y de texto (stream de la página)
        ByteArrayOutputStream cs = new ByteArrayOutputStream();

        // 1. Franja superior decorativa
        cs.write("0.1 0.46 0.82 rg\n".getBytes(StandardCharsets.US_ASCII)); // Azul moderno
        cs.write(String.format(java.util.Locale.US, "%.2f %.2f %.2f %.2f re f\n",
                margen, altoPagina - 65, anchoUtil, 32f).getBytes(StandardCharsets.US_ASCII));

        // 2. Título en blanco
        cs.write("BT\n/F1 14 Tf\n1 1 1 rg\n".getBytes(StandardCharsets.US_ASCII));
        cs.write(String.format(java.util.Locale.US, "%.2f %.2f Td (%s) Tj\nET\n",
                margen + 10, altoPagina - 52, escaparPDF(titulo)).getBytes(StandardCharsets.US_ASCII));

        // 3. Subtítulo con fecha
        String fecha = "Generado el: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
                + " | Patrón Bridge (FormatoSalida -> FormatoPDF)";
        cs.write("BT\n/F2 9 Tf\n0.3 0.3 0.3 rg\n".getBytes(StandardCharsets.US_ASCII));
        cs.write(String.format(java.util.Locale.US, "%.2f %.2f Td (%s) Tj\nET\n",
                margen, altoPagina - 82, escaparPDF(fecha)).getBytes(StandardCharsets.US_ASCII));

        // 4. Configuración de tabla
        int numCols = columnas.size();
        float anchoCol = anchoUtil / numCols;
        float yActual = altoPagina - 110;
        final float altoFila = 22f;

        // Encabezado de la tabla (fondo grisáceo y texto bold)
        cs.write("0.92 0.94 0.96 rg\n".getBytes(StandardCharsets.US_ASCII));
        cs.write(String.format(java.util.Locale.US, "%.2f %.2f %.2f %.2f re f\n",
                margen, yActual - 4, anchoUtil, altoFila).getBytes(StandardCharsets.US_ASCII));
        cs.write("0.7 0.75 0.8 RG 1 w\n".getBytes(StandardCharsets.US_ASCII));
        cs.write(String.format(java.util.Locale.US, "%.2f %.2f %.2f %.2f re S\n",
                margen, yActual - 4, anchoUtil, altoFila).getBytes(StandardCharsets.US_ASCII));

        cs.write("BT\n/F1 10 Tf\n0.1 0.2 0.3 rg\n".getBytes(StandardCharsets.US_ASCII));
        for (int i = 0; i < numCols; i++) {
            float xCol = margen + (i * anchoCol) + 6;
            cs.write(String.format(java.util.Locale.US, "1 0 0 1 %.2f %.2f Tm (%s) Tj\n",
                    xCol, yActual + 4, escaparPDF(columnas.get(i))).getBytes(StandardCharsets.US_ASCII));
        }
        cs.write("ET\n".getBytes(StandardCharsets.US_ASCII));
        yActual -= altoFila;

        // Filas de datos
        boolean alternar = false;
        for (List<String> fila : filas) {
            if (alternar) {
                cs.write("0.97 0.98 0.99 rg\n".getBytes(StandardCharsets.US_ASCII));
                cs.write(String.format(java.util.Locale.US, "%.2f %.2f %.2f %.2f re f\n",
                        margen, yActual - 4, anchoUtil, altoFila).getBytes(StandardCharsets.US_ASCII));
            }
            // Línea divisoria inferior
            cs.write("0.88 0.88 0.88 RG 0.5 w\n".getBytes(StandardCharsets.US_ASCII));
            cs.write(String.format(java.util.Locale.US, "%.2f %.2f m %.2f %.2f l S\n",
                    margen, yActual - 4, margen + anchoUtil, yActual - 4).getBytes(StandardCharsets.US_ASCII));

            cs.write("BT\n/F2 9 Tf\n0.15 0.15 0.15 rg\n".getBytes(StandardCharsets.US_ASCII));
            for (int i = 0; i < numCols && i < fila.size(); i++) {
                float xCol = margen + (i * anchoCol) + 6;
                cs.write(String.format(java.util.Locale.US, "1 0 0 1 %.2f %.2f Tm (%s) Tj\n",
                        xCol, yActual + 4, escaparPDF(fila.get(i))).getBytes(StandardCharsets.US_ASCII));
            }
            cs.write("ET\n".getBytes(StandardCharsets.US_ASCII));

            yActual -= altoFila;
            alternar = !alternar;
        }

        // 5. Pie de página con total
        yActual -= 10;
        String pie = "Total de registros: " + totalRegistros + " | Sistema de Control de Estudiantes (ADSW)";
        cs.write("BT\n/F1 10 Tf\n0.2 0.4 0.6 rg\n".getBytes(StandardCharsets.US_ASCII));
        cs.write(String.format(java.util.Locale.US, "%.2f %.2f Td (%s) Tj\nET\n",
                margen, yActual, escaparPDF(pie)).getBytes(StandardCharsets.US_ASCII));

        byte[] contenidoBytes = cs.toByteArray();

        // ── Estructura de objetos del archivo PDF ────────────────────────
        List<Long> offsets = new ArrayList<>();
        stream.write(new byte[]{'%', 'P', 'D', 'F', '-', '1', '.', '4', '\n', '%', (byte)0xE2, (byte)0xE3, (byte)0xCF, (byte)0xD3, '\n'});

        // Obj 1: Catálogo
        offsets.add((long) stream.size());
        stream.write("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n".getBytes(StandardCharsets.US_ASCII));

        // Obj 2: Árbol de Páginas
        offsets.add((long) stream.size());
        stream.write("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n".getBytes(StandardCharsets.US_ASCII));

        // Obj 3: Página
        offsets.add((long) stream.size());
        stream.write(String.format(java.util.Locale.US,
                "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.2f %.2f] "
                + "/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> "
                + "/Contents 6 0 R >>\nendobj\n",
                anchoPagina, altoPagina).getBytes(StandardCharsets.US_ASCII));

        // Obj 4: Fuente Helvetica-Bold
        offsets.add((long) stream.size());
        stream.write("4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n".getBytes(StandardCharsets.US_ASCII));

        // Obj 5: Fuente Helvetica regular
        offsets.add((long) stream.size());
        stream.write("5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n".getBytes(StandardCharsets.US_ASCII));

        // Obj 6: Stream de contenido de la página
        offsets.add((long) stream.size());
        stream.write(String.format(java.util.Locale.US,
                "6 0 obj\n<< /Length %d >>\nstream\n", contenidoBytes.length).getBytes(StandardCharsets.US_ASCII));
        stream.write(contenidoBytes);
        stream.write("\nendstream\nendobj\n".getBytes(StandardCharsets.US_ASCII));

        // Tabla de referencias cruzadas (xref)
        long xrefOffset = stream.size();
        stream.write(String.format(java.util.Locale.US, "xref\n0 %d\n0000000000 65535 f \n", offsets.size() + 1).getBytes(StandardCharsets.US_ASCII));
        for (Long off : offsets) {
            stream.write(String.format(java.util.Locale.US, "%010d 00000 n \n", off).getBytes(StandardCharsets.US_ASCII));
        }

        // Trailer
        stream.write(String.format(java.util.Locale.US,
                "trailer\n<< /Size %d /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n",
                offsets.size() + 1, xrefOffset).getBytes(StandardCharsets.US_ASCII));

        return stream.toByteArray();
    }

    private String escaparPDF(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\")
                    .replace("(", "\\(")
                    .replace(")", "\\)")
                    .replace("\r", " ")
                    .replace("\n", " ");
    }
}
