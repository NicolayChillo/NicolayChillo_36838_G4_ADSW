package presentacion;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import logica.ControlEstudiante;
import modelo.FabricaCarreras;
import modelo.Rol;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Ventana principal moderna con soporte de temas FlatLaf (Dark / Light)
 * y controles visualmente mejorados.
 *
 * Mantiene intacto el MVC:
 *  - Vista: VentanaPrincipal y paneles
 *  - Controlador: ControlEstudiante
 *  - Modelo: Estudiante, Carrera, FabricaCarreras
 *
 * Preserva los patrones estructurales:
 *  - Proxy: Autenticación, protección de escritura, log de bitácora
 *  - Flyweight: Carreras compartidas en pool
 *  - Bridge: Reportes y Formatos desacoplados
 */
public class VentanaPrincipal extends JFrame {

    private ControlEstudiante control;
    private boolean esModoOscuro = true;

    // Campos CRUD
    private final JTextField txtId = new JTextField(12);
    private final JTextField txtNombre = new JTextField(22);
    private final JSpinner spnEdad = new JSpinner(new SpinnerNumberModel(20, 1, 120, 1));
    private final JComboBox<String> cbxCarrera = new JComboBox<>(
            new String[]{"SOF", "TI", "MEC", "ELE"});

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"ID", "Nombre", "Edad", "Carrera", "Facultad", "Modalidad"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modeloTabla);

    // Paneles de patrones
    private PanelReporte panelReporte;
    private PanelFlyweight panelFlyweight;
    private PanelBitacora panelBitacora;

    // Barra de estado
    private final JLabel lblEstado = new JLabel(" Sistema listo.");
    private final JLabel lblRol = new JLabel();
    private final JButton btnTema = new JButton("☀ Modo Claro");

    public VentanaPrincipal() {
        super("Gestión de Estudiantes — Patrones Estructurales (Proxy · Flyweight · Bridge)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(950, 680));
    }

    public void iniciar() {
        VentanaLogin login = new VentanaLogin(null);
        login.setVisible(true);
        Rol rol = login.getRolSeleccionado();
        if (rol == null) {
            System.exit(0);
        }

        control = new ControlEstudiante(rol);
        panelReporte = new PanelReporte(control);
        panelFlyweight = new PanelFlyweight(control);
        panelBitacora = new PanelBitacora(control);

        initUI();
        actualizarRolLabel();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Placeholders modernos
        txtId.putClientProperty("JTextField.placeholderText", "Ej. L00123456");
        txtNombre.putClientProperty("JTextField.placeholderText", "Nombre completo");

        // Barra superior moderna
        add(crearBarraSuperior(), BorderLayout.NORTH);

        // Pestañas principales
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("📋  Gestión CRUD", crearPanelCrud());
        tabs.addTab("📊  Reportes (Bridge)", panelReporte);
        tabs.addTab("🔗  Pool Flyweight", panelFlyweight);
        tabs.addTab("🛡  Bitácora (Proxy)", panelBitacora);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            if (idx == 2) panelFlyweight.actualizar();
            if (idx == 3) panelBitacora.refrescar();
        });

        add(tabs, BorderLayout.CENTER);

        // Barra de estado inferior
        JPanel barraEstado = new JPanel(new BorderLayout());
        barraEstado.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        barraEstado.add(lblEstado, BorderLayout.WEST);
        barraEstado.add(lblRol, BorderLayout.EAST);
        add(barraEstado, BorderLayout.SOUTH);
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel pnlIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlIzq.setOpaque(false);
        JLabel lblTitulo = new JLabel("🎓 CRUD Estudiantes");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel lblSub = new JLabel("|   Arquitectura MVC + Patrones Estructurales");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        pnlIzq.add(lblTitulo);
        pnlIzq.add(lblSub);

        JPanel pnlDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlDer.setOpaque(false);

        // Botón cambiar tema
        btnTema.setFocusPainted(false);
        btnTema.putClientProperty("JButton.buttonType", "roundRect");
        btnTema.addActionListener(e -> alternarTema());

        // Botón cambiar rol
        JButton btnCambiarRol = new JButton("🔄 Cambiar Rol");
        btnCambiarRol.setFocusPainted(false);
        btnCambiarRol.putClientProperty("JButton.buttonType", "roundRect");
        btnCambiarRol.addActionListener(e -> cambiarRol());

        pnlDer.add(btnTema);
        pnlDer.add(btnCambiarRol);

        barra.add(pnlIzq, BorderLayout.WEST);
        barra.add(pnlDer, BorderLayout.EAST);
        return barra;
    }

    private void alternarTema() {
        esModoOscuro = !esModoOscuro;
        try {
            if (esModoOscuro) {
                FlatDarkLaf.setup();
                btnTema.setText("☀ Modo Claro");
            } else {
                FlatLightLaf.setup();
                btnTema.setText("🌙 Modo Oscuro");
            }
            SwingUtilities.updateComponentTreeUI(this);
            if (panelBitacora != null) panelBitacora.refrescar();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private JPanel crearPanelCrud() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(crearFormulario(), BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getSelectionModel().addListSelectionListener(e -> cargarFilaSeleccionada());

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(titulado("Estudiantes Registrados"));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearFormulario() {
        JPanel pForm = new JPanel(new BorderLayout(10, 10));

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(titulado("Datos del Estudiante"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        agregarCampo(campos, gbc, "ID único *:", txtId, 0);
        agregarCampo(campos, gbc, "Nombre *:", txtNombre, 1);
        agregarCampo(campos, gbc, "Edad *:", spnEdad, 2);
        agregarCampo(campos, gbc, "Carrera:", cbxCarrera, 3);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4;
        JLabel notaFW = new JLabel(
                "<html><i>💡 Flyweight: El objeto Carrera se reutiliza desde la memoria compartida de FabricaCarreras.</i></html>");
        notaFW.setForeground(Color.GRAY);
        notaFW.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        campos.add(notaFW, gbc);

        // Botones de acción
        JPanel botones = new JPanel(new GridLayout(4, 1, 6, 8));
        botones.setBorder(titulado("Operaciones"));

        JButton btnAgregar = boton("➕  Registrar", new Color(46, 125, 50));
        JButton btnActualizar = boton("✏  Actualizar", new Color(25, 118, 210));
        JButton btnEliminar = boton("🗑  Eliminar", new Color(198, 40, 40));
        JButton btnLimpiar = boton("✖  Limpiar", new Color(100, 100, 100));

        btnAgregar.addActionListener(e -> onAgregar());
        btnActualizar.addActionListener(e -> onActualizar());
        btnEliminar.addActionListener(e -> onEliminar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        btnAgregar.setToolTipText("RF-01: El Proxy valida permisos y Flyweight asigna la Carrera.");
        btnActualizar.setToolTipText("RF-02: Modifica datos manteniendo el ID inalterable.");
        btnEliminar.setToolTipText("RF-03: Solo permitido para rol ADMINISTRADOR.");

        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        pForm.add(campos, BorderLayout.CENTER);
        pForm.add(botones, BorderLayout.EAST);
        return pForm;
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc,
                              String etiqueta, JComponent campo, int fila) {
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = fila;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.gridy = fila;
        panel.add(campo, gbc);
    }

    private void onAgregar() {
        try {
            String id = txtId.getText().trim();
            String nombre = txtNombre.getText().trim();
            int edad = (int) spnEdad.getValue();
            String carrera = (String) cbxCarrera.getSelectedItem();

            control.agregarEstudiante(id, nombre, edad, carrera);
            estado("✅ [RF-01] Estudiante '" + nombre + "' registrado con éxito.", new Color(76, 175, 80));
            limpiarFormulario();
            refrescarTabla();
            panelFlyweight.actualizar();
        } catch (SecurityException ex) {
            estado("🛡 [PROXY] " + ex.getMessage(), new Color(239, 83, 80));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            estado("⚠ [VALIDACIÓN] " + ex.getMessage(), new Color(255, 152, 0));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onActualizar() {
        try {
            String id = txtId.getText().trim();
            String nombre = txtNombre.getText().trim();
            int edad = (int) spnEdad.getValue();
            String carrera = (String) cbxCarrera.getSelectedItem();

            if (control.actualizarEstudiante(id, nombre, edad, carrera)) {
                estado("✅ [RF-02] Estudiante ID=" + id + " actualizado (ID preservado).", new Color(76, 175, 80));
                limpiarFormulario();
                refrescarTabla();
            } else {
                estado("⚠ No existe un estudiante con ID: " + id, new Color(255, 152, 0));
                JOptionPane.showMessageDialog(this, "No se encontró el estudiante con ID: " + id,
                        "No Encontrado", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SecurityException ex) {
            estado("🛡 [PROXY] " + ex.getMessage(), new Color(239, 83, 80));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            estado("⚠ [VALIDACIÓN] " + ex.getMessage(), new Color(255, 152, 0));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEliminar() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione o ingrese el ID a eliminar.",
                    "ID Requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar al estudiante con ID: " + id + "?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            if (control.eliminarEstudiante(id)) {
                estado("✅ [RF-03] Estudiante ID=" + id + " eliminado.", new Color(76, 175, 80));
                limpiarFormulario();
                refrescarTabla();
                panelFlyweight.actualizar();
            } else {
                estado("⚠ No existe el estudiante con ID: " + id, new Color(255, 152, 0));
            }
        } catch (SecurityException ex) {
            estado("🛡 [PROXY] " + ex.getMessage(), new Color(239, 83, 80));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            estado("⚠ " + ex.getMessage(), new Color(255, 152, 0));
        }
    }

    private void cambiarRol() {
        VentanaLogin login = new VentanaLogin(this);
        login.setVisible(true);
        Rol nuevoRol = login.getRolSeleccionado();
        if (nuevoRol != null) {
            control.cambiarRol(nuevoRol);
            actualizarRolLabel();
            estado("🔄 [PROXY] Rol de sesión cambiado a: " + nuevoRol, new Color(171, 71, 188));
            panelBitacora.refrescar();
        }
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        for (var e : control.listarTodos()) {
            modeloTabla.addRow(new Object[]{
                    e.getId(), e.getNombre(), e.getEdad(),
                    e.getCarrera().getNombre(),
                    e.getCarrera().getFacultad(),
                    e.getCarrera().getModalidad()
            });
        }
    }

    private void cargarFilaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        txtId.setText((String) modeloTabla.getValueAt(fila, 0));
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
        spnEdad.setValue(modeloTabla.getValueAt(fila, 2));
        String nombreCarrera = (String) modeloTabla.getValueAt(fila, 3);
        for (var entry : FabricaCarreras.getPool().entrySet()) {
            if (entry.getValue().getNombre().equals(nombreCarrera)) {
                cbxCarrera.setSelectedItem(entry.getKey());
                break;
            }
        }
    }

    private void limpiarFormulario() {
        txtId.setText("");
        txtNombre.setText("");
        spnEdad.setValue(20);
        cbxCarrera.setSelectedIndex(0);
        tabla.clearSelection();
    }

    private void actualizarRolLabel() {
        Rol rol = control.getRol();
        lblRol.setText("  Sesión: [" + rol + "]  ");
        lblRol.setForeground(rol == Rol.ADMINISTRADOR ? new Color(76, 175, 80) : new Color(66, 165, 245));
        lblRol.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    private void estado(String mensaje, Color color) {
        lblEstado.setText(" " + mensaje);
        lblEstado.setForeground(color);
    }

    private JButton boton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        return btn;
    }

    private TitledBorder titulado(String t) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(4, 4, 4, 4),
                t, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12));
    }
}
