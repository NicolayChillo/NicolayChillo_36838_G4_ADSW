package presentacion;

import logica.ControlEstudiante;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

/**
 * Panel Bitácora — muestra el log del Patrón Proxy en tiempo real.
 *
 * El Proxy de registro (logging proxy) anota cada operación; este panel
 * la expone visualmente con colores según el tipo de acción.
 */
public class PanelBitacora extends JPanel {

    private final ControlEstudiante control;
    private final JTextPane txtLog = new JTextPane();
    private final JLabel    lblTotal = new JLabel("Entradas: 0");

    public PanelBitacora(ControlEstudiante control) {
        this.control = control;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        initComponents();
    }

    private void initComponents() {
        // Descripción
        JLabel desc = new JLabel(
                "<html>El <b>Patrón Proxy</b> intercepta cada llamada al repositorio real "
                + "y registra: hora, acción, rol y detalle.</html>");
        desc.setBorder(BorderFactory.createEmptyBorder(0, 4, 4, 4));

        // Botón refrescar
        JButton btnRefresh = new JButton("🔄  Actualizar bitácora");
        btnRefresh.setBackground(new Color(66, 165, 245));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.putClientProperty("JButton.buttonType", "roundRect");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.addActionListener(e -> refrescar());

        JButton btnLimpiar = new JButton("🗑  Limpiar vista");
        btnLimpiar.setBackground(new Color(239, 83, 80));
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.putClientProperty("JButton.buttonType", "roundRect");
        btnLimpiar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLimpiar.addActionListener(e -> txtLog.setText(""));

        JPanel norte = new JPanel(new BorderLayout(6, 6));
        norte.add(desc, BorderLayout.CENTER);
        JPanel bots = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bots.add(lblTotal);
        bots.add(btnRefresh);
        bots.add(btnLimpiar);
        norte.add(bots, BorderLayout.SOUTH);

        // Área de log
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtLog.setContentType("text/html");
        JScrollPane scroll = new JScrollPane(txtLog);
        scroll.setBorder(titulado("[PROXY] Bitácora de accesos al repositorio"));

        add(norte,  BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        refrescar();
    }

    public void refrescar() {
        List<String> log = control.obtenerBitacora();
        lblTotal.setText("Entradas: " + log.size());

        if (log.isEmpty()) {
            txtLog.setText("<html><body style='font-family:monospace;font-size:12px;'>"
                    + "<i>Sin registros todavía.</i></body></html>");
            return;
        }

        StringBuilder html = new StringBuilder(
                "<html><body style='font-family:monospace;font-size:12px;'>");
        for (String linea : log) {
            String color = colorDe(linea);
            html.append("<div style='color:").append(color).append(";margin:1px 0;'>")
                .append(linea.replace("<", "&lt;").replace(">", "&gt;"))
                .append("</div>");
        }
        html.append("</body></html>");
        txtLog.setText(html.toString());
        // Scroll al final
        txtLog.setCaretPosition(0);
        SwingUtilities.invokeLater(() ->
                txtLog.scrollToReference(null));
    }

    private String colorDe(String linea) {
        if (linea.contains("DENEGADO")) return "#c62828";   // rojo
        if (linea.contains("ELIMINAR")) return "#e65100";   // naranja
        if (linea.contains("GUARDAR"))  return "#1b5e20";   // verde oscuro
        if (linea.contains("ACTUALIZAR")) return "#0d47a1"; // azul oscuro
        if (linea.contains("LISTAR"))   return "#37474f";   // gris azulado
        if (linea.contains("ROL"))      return "#6a1b9a";   // morado
        if (linea.contains("INIT"))     return "#795548";   // marrón
        return "#212121";
    }

    private TitledBorder titulado(String t) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(4, 4, 4, 4),
                t, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12));
    }
}
