package presentacion;

import modelo.Rol;
import javax.swing.*;
import java.awt.*;

/**
 * Ventana de inicio de sesión moderna (selección de rol).
 * Preserva la lógica del Proxy de protección: el rol elegido
 * determina qué operaciones estarán habilitadas.
 */
public class VentanaLogin extends JDialog {

    private Rol rolSeleccionado = null;

    public VentanaLogin(Frame owner) {
        super(owner, "Inicio de Sesión - Patrones Estructurales", true);
        initComponents();
        pack();
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void initComponents() {
        setLayout(new BorderLayout(14, 14));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        // Header
        JPanel pnlHeader = new JPanel(new GridLayout(2, 1, 4, 4));
        JLabel titulo = new JLabel("Seleccione su Rol de Acceso", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel sub = new JLabel(
                "<html><center style='color:#9E9E9E;'>El <b>Proxy de protección</b> interceptará las peticiones<br>"
                + "según los privilegios asignados.</center></html>",
                SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        pnlHeader.add(titulo);
        pnlHeader.add(sub);
        add(pnlHeader, BorderLayout.NORTH);

        // Panel central con botones modernos
        JPanel centro = new JPanel(new GridLayout(2, 1, 12, 12));
        centro.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        JButton btnAdmin = new JButton("🔑   ADMINISTRADOR  (Lectura y Escritura)");
        btnAdmin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAdmin.setBackground(new Color(30, 136, 229));
        btnAdmin.setForeground(Color.WHITE);
        btnAdmin.setFocusPainted(false);
        btnAdmin.setPreferredSize(new Dimension(340, 46));
        btnAdmin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAdmin.putClientProperty("JButton.buttonType", "roundRect");
        btnAdmin.addActionListener(e -> confirmar(Rol.ADMINISTRADOR));

        JButton btnConsulta = new JButton("👁   CONSULTA  (Solo Lectura / Reportes)");
        btnConsulta.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnConsulta.setBackground(new Color(46, 125, 50));
        btnConsulta.setForeground(Color.WHITE);
        btnConsulta.setFocusPainted(false);
        btnConsulta.setPreferredSize(new Dimension(340, 46));
        btnConsulta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConsulta.putClientProperty("JButton.buttonType", "roundRect");
        btnConsulta.addActionListener(e -> confirmar(Rol.CONSULTA));

        centro.add(btnAdmin);
        centro.add(btnConsulta);
        add(centro, BorderLayout.CENTER);
    }

    private void confirmar(Rol rol) {
        this.rolSeleccionado = rol;
        dispose();
    }

    public Rol getRolSeleccionado() {
        return rolSeleccionado;
    }
}
