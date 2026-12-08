package presentacion;

import logica.ControlEstudiante;
import presentacion.reportes.*;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

/**
 * Panel de Reporte — expone el PATRÓN BRIDGE en la GUI.
 *
 * El usuario puede combinar de forma independiente:
 *   · Abstracción  → tipo de reporte (Completo / Resumido)
 *   · Implementador → formato de salida (Tabla / CSV / JSON)
 */
public class PanelReporte extends JPanel {

    private final ControlEstudiante control;

    private final JRadioButton rbCompleto   = new JRadioButton("Reporte Completo", true);
    private final JRadioButton rbResumido   = new JRadioButton("Reporte Resumido");
    private final JRadioButton rbTabla      = new JRadioButton("Tabla",  true);
    private final JRadioButton rbCSV        = new JRadioButton("CSV");
    private final JRadioButton rbJSON       = new JRadioButton("JSON");
    private final JRadioButton rbPDF        = new JRadioButton("PDF (Documento)");
    private final JTextArea    txtSalida    = new JTextArea();
    private final JLabel       lblBridge    = new JLabel();

    public PanelReporte(ControlEstudiante control) {
        this.control = control;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        initComponents();
    }

    private void initComponents() {
        // ── Opciones Bridge ───────────────────────────────────────────────
        JPanel opciones = new JPanel(new GridLayout(1, 2, 8, 0));

        JPanel panelReporte = new JPanel(new GridLayout(3, 1, 4, 4));
        panelReporte.setBorder(titulado("Abstracción (tipo de reporte)"));
        ButtonGroup grpReporte = new ButtonGroup();
        grpReporte.add(rbCompleto);
        grpReporte.add(rbResumido);
        panelReporte.add(new JLabel("Patrón Bridge — elige QUÉ mostrar:"));
        panelReporte.add(rbCompleto);
        panelReporte.add(rbResumido);

        JPanel panelFormato = new JPanel(new GridLayout(5, 1, 4, 4));
        panelFormato.setBorder(titulado("Implementador (formato de salida)"));
        ButtonGroup grpFormato = new ButtonGroup();
        grpFormato.add(rbTabla);
        grpFormato.add(rbCSV);
        grpFormato.add(rbJSON);
        grpFormato.add(rbPDF);
        panelFormato.add(new JLabel("Patrón Bridge — elige CÓMO mostrar:"));
        panelFormato.add(rbTabla);
        panelFormato.add(rbCSV);
        panelFormato.add(rbJSON);
        panelFormato.add(rbPDF);

        opciones.add(panelReporte);
        opciones.add(panelFormato);

        // ── Botón generar ─────────────────────────────────────────────────
        JButton btnGenerar = new JButton("▶  Generar Reporte");
        btnGenerar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnGenerar.setBackground(new Color(25, 118, 210));
        btnGenerar.setForeground(Color.WHITE);
        btnGenerar.setFocusPainted(false);
        btnGenerar.putClientProperty("JButton.buttonType", "roundRect");
        btnGenerar.addActionListener(e -> generarReporte());

        // ── Info Bridge activo ────────────────────────────────────────────
        lblBridge.setFont(new Font("Monospaced", Font.ITALIC, 11));
        lblBridge.setForeground(new Color(100, 100, 100));
        lblBridge.setText("Seleccione opciones y presione Generar.");

        // ── Área de salida ────────────────────────────────────────────────
        txtSalida.setEditable(false);
        txtSalida.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(txtSalida);
        scroll.setBorder(titulado("Salida del reporte"));

        // ── Ensamble ──────────────────────────────────────────────────────
        JPanel norte = new JPanel(new BorderLayout(4, 4));
        norte.add(opciones, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(btnGenerar);
        acciones.add(lblBridge);
        norte.add(acciones, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(scroll,  BorderLayout.CENTER);
    }

    private void generarReporte() {
        // PATRON ITERATOR: el panel ya no recibe una List, pide un iterador.
        if (!control.iteradorTodos().tieneSiguiente()) {
            txtSalida.setText("No hay estudiantes registrados todavía.");
            return;
        }

        // Elegir implementador (formato) — Bridge
        FormatoSalida formato;
        if (rbCSV.isSelected())       formato = new FormatoCSV();
        else if (rbJSON.isSelected()) formato = new FormatoJSON();
        else if (rbPDF.isSelected())  formato = new FormatoPDF();
        else                          formato = new FormatoTabla();

        // Elegir abstracción (reporte) — Bridge
        ReporteEstudiantes reporte = rbResumido.isSelected()
                ? new ReporteResumido(formato)
                : new ReporteCompleto(formato);

        lblBridge.setText("Bridge: " + reporte.getClass().getSimpleName()
                + " ↔ " + formato.getClass().getSimpleName()
                + "  ·  Iterator: recorre estudiantes sin exponer la List");

        txtSalida.setText(reporte.generar(control.iteradorTodos()));
        txtSalida.setCaretPosition(0);
    }

    private TitledBorder titulado(String titulo) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(4, 4, 4, 4),
                titulo, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12));
    }
}
