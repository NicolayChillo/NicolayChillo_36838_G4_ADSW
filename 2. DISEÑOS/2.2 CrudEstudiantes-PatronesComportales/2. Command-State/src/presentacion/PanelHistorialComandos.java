package presentacion;

import logica.ControlEstudiante;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

/**
 * Panel Comandos — expone el PATRÓN COMMAND en la GUI.
 *
 * Muestra las pilas de Deshacer (Undo) y Rehacer (Redo), junto con el
 * historial cronológico de comandos ejecutados sobre los estudiantes.
 */
public class PanelHistorialComandos extends JPanel {

    private final ControlEstudiante control;
    private final Runnable alCambiarDatos;
    private final JTextPane txtHistorial = new JTextPane();
    private final JLabel lblResumen = new JLabel("Deshacer: 0 | Rehacer: 0");
    private final JButton btnDeshacer = new JButton("↩  Deshacer");
    private final JButton btnRehacer = new JButton("↪  Rehacer");

    public PanelHistorialComandos(ControlEstudiante control, Runnable alCambiarDatos) {
        this.control = control;
        this.alCambiarDatos = alCambiarDatos;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        initComponents();
    }

    private void initComponents() {
        JLabel desc = new JLabel(
                "<html>El <b>Patrón Command</b> encapsula cada operación de escritura (Registrar, Actualizar, Eliminar y Cambio de Estado) "
                        + "en un objeto reversible con soporte para <b>Deshacer</b> y <b>Rehacer</b>.</html>");
        desc.setBorder(BorderFactory.createEmptyBorder(0, 4, 4, 4));

        configurarBoton(btnDeshacer, new Color(255, 143, 0));
        configurarBoton(btnRehacer, new Color(2, 136, 209));
        btnDeshacer.addActionListener(e -> ejecutarUndo());
        btnRehacer.addActionListener(e -> ejecutarRedo());

        JButton btnRefrescar = new JButton("🔄  Actualizar");
        configurarBoton(btnRefrescar, new Color(96, 125, 139));
        btnRefrescar.addActionListener(e -> refrescar());

        JPanel norte = new JPanel(new BorderLayout(6, 6));
        norte.add(desc, BorderLayout.CENTER);

        JPanel bots = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblResumen.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bots.add(lblResumen);
        bots.add(btnDeshacer);
        bots.add(btnRehacer);
        bots.add(btnRefrescar);
        norte.add(bots, BorderLayout.SOUTH);

        txtHistorial.setEditable(false);
        txtHistorial.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtHistorial.setContentType("text/html");
        JScrollPane scroll = new JScrollPane(txtHistorial);
        scroll.setBorder(titulado("[COMMAND] Historial de comandos ejecutados, deshechos y rehechos"));

        add(norte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        refrescar();
    }

    private void configurarBoton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    private void ejecutarUndo() {
        try {
            String desc = control.deshacer();
            if (alCambiarDatos != null) alCambiarDatos.run();
            JOptionPane.showMessageDialog(this, "Se deshizo: " + desc,
                    "Deshacer (Command)", JOptionPane.INFORMATION_MESSAGE);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Deshacer (Command)", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ejecutarRedo() {
        try {
            String desc = control.rehacer();
            if (alCambiarDatos != null) alCambiarDatos.run();
            JOptionPane.showMessageDialog(this, "Se rehízo: " + desc,
                    "Rehacer (Command)", JOptionPane.INFORMATION_MESSAGE);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Rehacer (Command)", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refrescar() {
        btnDeshacer.setEnabled(control.puedeDeshacer());
        btnRehacer.setEnabled(control.puedeRehacer());
        btnDeshacer.setToolTipText(control.puedeDeshacer()
                ? "Deshacer: " + control.getDescripcionDeshacer()
                : "No hay operaciones para deshacer");
        btnRehacer.setToolTipText(control.puedeRehacer()
                ? "Rehacer: " + control.getDescripcionRehacer()
                : "No hay operaciones para rehacer");

        lblResumen.setText("Pila Undo: " + control.getTotalDeshacer()
                + "  |  Pila Redo: " + control.getTotalRehacer());

        List<String> historial = control.obtenerHistorialComandos();
        if (historial.isEmpty()) {
            txtHistorial.setText("<html><body style='font-family:monospace;font-size:12px;'>"
                    + "<i>Sin comandos ejecutados todavía.</i></body></html>");
            return;
        }

        StringBuilder html = new StringBuilder(
                "<html><body style='font-family:monospace;font-size:12px;'>");
        for (String linea : historial) {
            String color = colorDe(linea);
            html.append("<div style='color:").append(color).append(";margin:2px 0;'>")
                .append(linea.replace("<", "&lt;").replace(">", "&gt;"))
                .append("</div>");
        }
        html.append("</body></html>");
        txtHistorial.setText(html.toString());
        txtHistorial.setCaretPosition(0);
    }

    private String colorDe(String linea) {
        if (linea.contains("DESHECHO")) return "#ef6c00";
        if (linea.contains("REHECHO"))  return "#0277bd";
        if (linea.contains("EJECUTADO")) return "#2e7d32";
        return "#212121";
    }

    private TitledBorder titulado(String t) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(4, 4, 4, 4),
                t, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12));
    }
}
