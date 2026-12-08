package presentacion;

import logica.ControlEstudiante;
import modelo.Carrera;
import modelo.Estudiante;
import modelo.FabricaCarreras;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.Map;

/**
 * Panel Flyweight — muestra en tiempo real el pool de objetos Carrera
 * compartidos y las estadísticas de ahorro de memoria.
 */
public class PanelFlyweight extends JPanel {

    private final ControlEstudiante control;

    private final DefaultTableModel modeloPool      = new DefaultTableModel(
            new String[]{"Código", "Nombre", "Facultad", "Modalidad", "hashCode (compartido)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel modeloEstudiante = new DefaultTableModel(
            new String[]{"Estudiante", "Carrera", "hashCode objeto"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JLabel lblStats = new JLabel();

    public PanelFlyweight(ControlEstudiante control) {
        this.control = control;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        initComponents();
    }

    private void initComponents() {
        JButton btnActualizar = new JButton("🔄  Actualizar estadísticas Flyweight");
        btnActualizar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnActualizar.setBackground(new Color(249, 168, 37));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFocusPainted(false);
        btnActualizar.putClientProperty("JButton.buttonType", "roundRect");
        btnActualizar.addActionListener(e -> actualizar());

        // Descripción del patrón
        JLabel desc = new JLabel(
                "<html>El <b>Patrón Flyweight</b> reutiliza objetos <i>Carrera</i> compartidos entre estudiantes."
                + " El mismo hashCode en la tabla confirma que es <b>el mismo objeto en memoria</b>.</html>");
        desc.setBorder(BorderFactory.createEmptyBorder(0, 4, 4, 4));

        JPanel norte = new JPanel(new BorderLayout(6, 6));
        norte.add(desc, BorderLayout.CENTER);
        norte.add(btnActualizar, BorderLayout.EAST);

        // Panel de estadísticas
        lblStats.setFont(new Font("Monospaced", Font.PLAIN, 12));
        lblStats.setBorder(titulado("Estadísticas del pool"));
        lblStats.setForeground(new Color(20, 100, 20));

        // Tablas
        JTable tablaPool = new JTable(modeloPool);
        tablaPool.setRowHeight(22);
        tablaPool.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaPool.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        JScrollPane scrollPool = new JScrollPane(tablaPool);
        scrollPool.setBorder(titulado("Pool de Carreras (objetos compartidos — estado intrínseco)"));
        scrollPool.setPreferredSize(new Dimension(0, 160));

        JTable tablaEst = new JTable(modeloEstudiante);
        tablaEst.setRowHeight(22);
        tablaEst.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaEst.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        JScrollPane scrollEst = new JScrollPane(tablaEst);
        scrollEst.setBorder(titulado("Estudiantes y su referencia Flyweight compartida"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollPool, scrollEst);
        split.setDividerLocation(180);
        split.setResizeWeight(0.35);

        add(norte,   BorderLayout.NORTH);
        add(lblStats, BorderLayout.CENTER);
        add(split,   BorderLayout.SOUTH);
        setPreferredSize(new Dimension(0, 500));

        actualizar();
    }

    public void actualizar() {
        // Pool de carreras
        modeloPool.setRowCount(0);
        for (Map.Entry<String, Carrera> entry : FabricaCarreras.getPool().entrySet()) {
            Carrera c = entry.getValue();
            modeloPool.addRow(new Object[]{
                    c.getCodigo(), c.getNombre(), c.getFacultad(), c.getModalidad(),
                    "@" + Integer.toHexString(System.identityHashCode(c))
            });
        }

        // Estudiantes con su hashCode de Carrera (PATRON ITERATOR)
        modeloEstudiante.setRowCount(0);
        int estudiantes = 0;
        var iterador = control.iteradorTodos();
        while (iterador.tieneSiguiente()) {
            Estudiante e = iterador.siguiente();
            estudiantes++;
            modeloEstudiante.addRow(new Object[]{
                    e.getNombreCompleto() + " (" + e.getId() + ")",
                    e.getCarrera().getCodigo() + " – " + e.getCarrera().getNombre(),
                    "@" + Integer.toHexString(System.identityHashCode(e.getCarrera()))
            });
        }

        // Stats
        int solicitudes = FabricaCarreras.getSolicitudes();
        int instancias  = FabricaCarreras.getInstanciasCreadas();
        lblStats.setText(String.format(
                "<html>&nbsp;&nbsp;Solicitudes a la fábrica: <b>%d</b> &nbsp;|&nbsp; "
                + "Objetos Carrera creados: <b>%d</b> &nbsp;|&nbsp; "
                + "Estudiantes totales: <b>%d</b> &nbsp;|&nbsp; "
                + "Ahorro (objetos no creados): <b>%d</b></html>",
                solicitudes, instancias, estudiantes,
                Math.max(0, solicitudes - instancias)));
    }

    private TitledBorder titulado(String t) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(4, 4, 4, 4),
                t, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12));
    }
}
