package presentacion;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import logica.ControlEstudiante;
import modelo.Estudiante;
import modelo.FabricaCarreras;
import modelo.Rol;
import modelo.estados.TransicionEstado;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Locale;

/**
 * Ventana principal moderna con soporte de temas FlatLaf (Dark / Light)
 * y controles visualmente mejorados.
 *
 * Mantiene intacto el MVC:
 *  - Vista: VentanaPrincipal y paneles
 *  - Controlador: ControlEstudiante
 *  - Modelo: Estudiante, Carrera, FabricaCarreras
 *
 * Preserva los patrones estructurales e incorpora los comportamentales:
 *  - Proxy: Autenticación, protección de escritura, log de bitácora
 *  - Flyweight: Carreras compartidas en pool
 *  - Bridge: Reportes y Formatos desacoplados
 *  - Command: Operaciones reversibles (Deshacer / Rehacer) e historial
 *  - State: Estados académicos del estudiante (Activo, Suspendido, Egresado, Retirado)
 */
public class VentanaPrincipal extends JFrame {

    private ControlEstudiante control;
    private boolean esModoOscuro = true;

    // Campos CRUD
    private final JTextField txtId = new JTextField(12);
    private final JTextField txtApellidos = new JTextField(18);
    private final JTextField txtNombres = new JTextField(18);
    private final JTextField txtEmail = new JTextField(20);
    private final JSpinner spnEdad = new JSpinner(new SpinnerNumberModel(20, 1, 120, 1));
    private final JComboBox<String> cbxCarrera = new JComboBox<>(
            new String[]{"SOF", "TI", "MEC", "ELE"});

    // Notas y campos calculados / de solo lectura
    private final JTextField txtNotaP1 = new JTextField(6);
    private final JTextField txtNotaP2 = new JTextField(6);
    private final JTextField txtNotaP3 = new JTextField(6);
    private final JTextField txtPromedio = new JTextField(8);
    private final JTextField txtResultado = new JTextField(10);
    private final JTextField txtEstadoAcademico = new JTextField(10);

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"ID", "Apellidos", "Nombres", "Email",
                    "P1", "P2", "P3", "Promedio", "Resultado", "Estado", "Edad", "Carrera"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modeloTabla);

    // Paneles de patrones
    private PanelReporte panelReporte;
    private PanelFlyweight panelFlyweight;
    private PanelBitacora panelBitacora;
    private PanelHistorialComandos panelComandos;

    // Barra de estado y botones Command
    private final JLabel lblEstado = new JLabel(" Sistema listo.");
    private final JLabel lblRol = new JLabel();
    private final JButton btnTema = new JButton("☀ Modo Claro");
    private final JButton btnDeshacer = new JButton("↩ Deshacer");
    private final JButton btnRehacer = new JButton("↪ Rehacer");

    public VentanaPrincipal() {
        super("Gestión de Estudiantes — Patrones (Proxy · Flyweight · Bridge · Command · State)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 740));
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
        panelComandos = new PanelHistorialComandos(control, this::sincronizarDespuesDeComando);

        initUI();
        actualizarRolLabel();
        actualizarBotonesCommand();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Placeholders modernos
        txtId.putClientProperty("JTextField.placeholderText", "Ej. L00123456");
        txtApellidos.putClientProperty("JTextField.placeholderText", "Apellidos");
        txtNombres.putClientProperty("JTextField.placeholderText", "Nombres");
        txtEmail.putClientProperty("JTextField.placeholderText", "usuario@dominio");
        txtNotaP1.putClientProperty("JTextField.placeholderText", "0.00");
        txtNotaP2.putClientProperty("JTextField.placeholderText", "0.00");
        txtNotaP3.putClientProperty("JTextField.placeholderText", "0.00");

        // Promedio y resultado son calculados: el usuario no los edita
        txtPromedio.setEditable(false);
        txtPromedio.setFocusable(false);
        txtPromedio.setToolTipText("Calculado automáticamente: (P1 + P2 + P3) / 3, con 2 decimales.");
        txtResultado.setEditable(false);
        txtResultado.setFocusable(false);
        txtResultado.setToolTipText("Calculado automáticamente: Aprobado si el promedio es >= 14.");
        txtEstadoAcademico.setEditable(false);
        txtEstadoAcademico.setFocusable(false);
        txtEstadoAcademico.setText("Activo");
        txtEstadoAcademico.setToolTipText("Patrón State: controla si se puede editar y las transiciones válidas.");

        // Recalcular promedio/resultado mientras se escriben las notas
        DocumentListener recalculo = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarPromedio(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarPromedio(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarPromedio(); }
        };
        txtNotaP1.getDocument().addDocumentListener(recalculo);
        txtNotaP2.getDocument().addDocumentListener(recalculo);
        txtNotaP3.getDocument().addDocumentListener(recalculo);

        // Barra superior moderna
        add(crearBarraSuperior(), BorderLayout.NORTH);

        // Pestañas principales
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("📋  Gestión CRUD", crearPanelCrud());
        tabs.addTab("📊  Reportes (Bridge)", panelReporte);
        tabs.addTab("🔗  Pool Flyweight", panelFlyweight);
        tabs.addTab("🛡  Bitácora (Proxy)", panelBitacora);
        tabs.addTab("↩  Comandos (Command)", panelComandos);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            if (idx == 2) panelFlyweight.actualizar();
            if (idx == 3) panelBitacora.refrescar();
            if (idx == 4) panelComandos.refrescar();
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
        JLabel lblSub = new JLabel("|   MVC + Proxy · Flyweight · Bridge · Command · State");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        pnlIzq.add(lblTitulo);
        pnlIzq.add(lblSub);

        JPanel pnlDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlDer.setOpaque(false);

        // Botones Command (Deshacer / Rehacer)
        btnDeshacer.setFocusPainted(false);
        btnDeshacer.putClientProperty("JButton.buttonType", "roundRect");
        btnDeshacer.addActionListener(e -> onDeshacer());

        btnRehacer.setFocusPainted(false);
        btnRehacer.putClientProperty("JButton.buttonType", "roundRect");
        btnRehacer.addActionListener(e -> onRehacer());

        // Botón cambiar tema
        btnTema.setFocusPainted(false);
        btnTema.putClientProperty("JButton.buttonType", "roundRect");
        btnTema.addActionListener(e -> alternarTema());

        // Botón cambiar rol
        JButton btnCambiarRol = new JButton("🔄 Cambiar Rol");
        btnCambiarRol.setFocusPainted(false);
        btnCambiarRol.putClientProperty("JButton.buttonType", "roundRect");
        btnCambiarRol.addActionListener(e -> cambiarRol());

        pnlDer.add(btnDeshacer);
        pnlDer.add(btnRehacer);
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
            if (panelComandos != null) panelComandos.refrescar();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private JPanel crearPanelCrud() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel norteCrud = new JPanel(new BorderLayout(8, 8));
        norteCrud.add(crearFormulario(), BorderLayout.CENTER);
        norteCrud.add(crearBarraEstadoAcademico(), BorderLayout.SOUTH);
        panel.add(norteCrud, BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] anchos = {95, 125, 125, 180, 50, 50, 50, 75, 90, 90, 50, 145};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        tabla.getSelectionModel().addListSelectionListener(e -> cargarFilaSeleccionada());

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(titulado("Estudiantes Registrados"));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearBarraEstadoAcademico() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        barra.setBorder(titulado("Estado Académico (Patrón State)"));

        JLabel info = new JLabel("Cambiar estado del estudiante seleccionado:");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        barra.add(info);

        JButton btnActivar = boton("▶  Activar", new Color(46, 125, 50));
        JButton btnSuspender = boton("⏸  Suspender", new Color(245, 124, 0));
        JButton btnGraduar = boton("🎓  Graduar", new Color(106, 27, 154));
        JButton btnRetirar = boton("🚪  Retirar", new Color(198, 40, 40));

        btnActivar.addActionListener(e -> onCambiarEstado(TransicionEstado.ACTIVAR));
        btnSuspender.addActionListener(e -> onCambiarEstado(TransicionEstado.SUSPENDER));
        btnGraduar.addActionListener(e -> onCambiarEstado(TransicionEstado.GRADUAR));
        btnRetirar.addActionListener(e -> onCambiarEstado(TransicionEstado.RETIRAR));

        btnActivar.setToolTipText("State: reactiva un estudiante Suspendido o Retirado.");
        btnSuspender.setToolTipText("State: suspende temporalmente y bloquea la edición.");
        btnGraduar.setToolTipText("State: gradúa (Egresado) si está Activo y tiene promedio >= 14.00.");
        btnRetirar.setToolTipText("State: retira al estudiante y bloquea la edición.");

        barra.add(btnActivar);
        barra.add(btnSuspender);
        barra.add(btnGraduar);
        barra.add(btnRetirar);
        return barra;
    }

    private JPanel crearFormulario() {
        JPanel pForm = new JPanel(new BorderLayout(10, 10));

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(titulado("Datos del Estudiante"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.anchor = GridBagConstraints.WEST;

        int fila = 0;
        agregarCampo(campos, gbc, "ID único *:", txtId, fila, 0);
        agregarCampo(campos, gbc, "Apellidos *:", txtApellidos, fila, 2);
        fila++;
        agregarCampo(campos, gbc, "Nombres *:", txtNombres, fila, 0);
        agregarCampo(campos, gbc, "Email *:", txtEmail, fila, 2);
        fila++;
        agregarCampo(campos, gbc, "Edad *:", spnEdad, fila, 0);
        agregarCampo(campos, gbc, "Carrera:", cbxCarrera, fila, 2);
        fila++;
        agregarCampo(campos, gbc, "Nota P1 *:", txtNotaP1, fila, 0);
        agregarCampo(campos, gbc, "Nota P2 *:", txtNotaP2, fila, 2);
        fila++;
        agregarCampo(campos, gbc, "Nota P3 *:", txtNotaP3, fila, 0);
        agregarCampo(campos, gbc, "Promedio:", txtPromedio, fila, 2);
        fila++;
        agregarCampo(campos, gbc, "Resultado:", txtResultado, fila, 0);
        agregarCampo(campos, gbc, "Estado (State):", txtEstadoAcademico, fila, 2);
        fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 4;
        gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel notaFW = new JLabel(
                "<html><i>💡 Flyweight: El objeto Carrera se reutiliza desde la memoria compartida de FabricaCarreras."
                + "  |  Promedio y Resultado se calculan automáticamente.</i></html>");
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
                              String etiqueta, JComponent campo, int fila, int columna) {
        gbc.gridwidth = 1;
        gbc.gridy = fila;
        gbc.gridx = columna;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lbl, gbc);
        gbc.gridx = columna + 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, gbc);
    }

    private void onAgregar() {
        try {
            String id = txtId.getText().trim();
            String apellidos = txtApellidos.getText().trim();
            String nombres = txtNombres.getText().trim();
            String email = txtEmail.getText().trim();
            double notaP1 = leerNota(txtNotaP1, "Nota P1");
            double notaP2 = leerNota(txtNotaP2, "Nota P2");
            double notaP3 = leerNota(txtNotaP3, "Nota P3");
            int edad = (int) spnEdad.getValue();
            String carrera = (String) cbxCarrera.getSelectedItem();

            control.agregarEstudiante(id, apellidos, nombres, email,
                    notaP1, notaP2, notaP3, edad, carrera);
            estado("✅ [RF-01] Estudiante '" + nombres + " " + apellidos + "' registrado con éxito.",
                    new Color(76, 175, 80));
            limpiarFormulario();
            sincronizarDespuesDeComando();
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
            String apellidos = txtApellidos.getText().trim();
            String nombres = txtNombres.getText().trim();
            String email = txtEmail.getText().trim();
            double notaP1 = leerNota(txtNotaP1, "Nota P1");
            double notaP2 = leerNota(txtNotaP2, "Nota P2");
            double notaP3 = leerNota(txtNotaP3, "Nota P3");
            int edad = (int) spnEdad.getValue();
            String carrera = (String) cbxCarrera.getSelectedItem();

            if (control.actualizarEstudiante(id, apellidos, nombres, email,
                    notaP1, notaP2, notaP3, edad, carrera)) {
                estado("✅ [RF-02] Estudiante ID=" + id + " actualizado (ID preservado).",
                        new Color(76, 175, 80));
                limpiarFormulario();
                sincronizarDespuesDeComando();
            } else {
                estado("⚠ No existe un estudiante con ID: " + id, new Color(255, 152, 0));
                JOptionPane.showMessageDialog(this, "No se encontró el estudiante con ID: " + id,
                        "No Encontrado", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SecurityException ex) {
            estado("🛡 [PROXY] " + ex.getMessage(), new Color(239, 83, 80));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalStateException ex) {
            estado("🔒 [STATE] " + ex.getMessage(), new Color(255, 152, 0));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Restricción de Estado (State)", JOptionPane.WARNING_MESSAGE);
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
                sincronizarDespuesDeComando();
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

    private void onCambiarEstado(TransicionEstado transicion) {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un estudiante de la tabla o ingrese su ID.",
                    "ID Requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String nuevoEstado = control.cambiarEstadoEstudiante(id, transicion);
            estado("🔁 [STATE] Estudiante ID=" + id + " pasó a estado '" + nuevoEstado + "'.",
                    new Color(156, 39, 176));
            sincronizarDespuesDeComando();
            Estudiante actualizado = control.buscarPorId(id);
            if (actualizado != null) {
                mostrarEstadoAcademico(actualizado.getNombreEstado());
            }
        } catch (SecurityException ex) {
            estado("🛡 [PROXY] " + ex.getMessage(), new Color(239, 83, 80));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalStateException ex) {
            estado("⚠ [STATE] " + ex.getMessage(), new Color(255, 152, 0));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transición no permitida (State)", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            estado("⚠ " + ex.getMessage(), new Color(255, 152, 0));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDeshacer() {
        try {
            String desc = control.deshacer();
            estado("↩ [COMMAND] Deshecho: " + desc, new Color(255, 167, 38));
            limpiarFormulario();
            sincronizarDespuesDeComando();
        } catch (SecurityException ex) {
            estado("🛡 [PROXY] " + ex.getMessage(), new Color(239, 83, 80));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            estado("⚠ [COMMAND] " + ex.getMessage(), new Color(255, 152, 0));
        }
    }

    private void onRehacer() {
        try {
            String desc = control.rehacer();
            estado("↪ [COMMAND] Rehecho: " + desc, new Color(66, 165, 245));
            limpiarFormulario();
            sincronizarDespuesDeComando();
        } catch (SecurityException ex) {
            estado("🛡 [PROXY] " + ex.getMessage(), new Color(239, 83, 80));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso Denegado (Proxy)", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            estado("⚠ [COMMAND] " + ex.getMessage(), new Color(255, 152, 0));
        }
    }

    private void sincronizarDespuesDeComando() {
        refrescarTabla();
        panelFlyweight.actualizar();
        panelBitacora.refrescar();
        panelComandos.refrescar();
        actualizarBotonesCommand();
    }

    private void actualizarBotonesCommand() {
        btnDeshacer.setEnabled(control.puedeDeshacer());
        btnRehacer.setEnabled(control.puedeRehacer());
        btnDeshacer.setToolTipText(control.puedeDeshacer()
                ? "Deshacer: " + control.getDescripcionDeshacer()
                : "No hay operaciones para deshacer");
        btnRehacer.setToolTipText(control.puedeRehacer()
                ? "Rehacer: " + control.getDescripcionRehacer()
                : "No hay operaciones para rehacer");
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
        for (Estudiante e : control.listarTodos()) {
            modeloTabla.addRow(new Object[]{
                    e.getId(), e.getApellidos(), e.getNombres(), e.getEmail(),
                    formatearNota(e.getNotaP1()), formatearNota(e.getNotaP2()),
                    formatearNota(e.getNotaP3()), e.getPromedioFormateado(),
                    e.getResultado(), e.getNombreEstado(), e.getEdad(), e.getCarrera().getNombre()
            });
        }
    }

    private void cargarFilaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;

        String id = (String) modeloTabla.getValueAt(fila, 0);
        Estudiante seleccionado = control.buscarPorId(id);
        if (seleccionado == null) return;

        txtId.setText(seleccionado.getId());
        txtApellidos.setText(seleccionado.getApellidos());
        txtNombres.setText(seleccionado.getNombres());
        txtEmail.setText(seleccionado.getEmail());
        txtNotaP1.setText(formatearNota(seleccionado.getNotaP1()));
        txtNotaP2.setText(formatearNota(seleccionado.getNotaP2()));
        txtNotaP3.setText(formatearNota(seleccionado.getNotaP3()));
        spnEdad.setValue(seleccionado.getEdad());

        String nombreCarrera = seleccionado.getCarrera().getNombre();
        for (var entry : FabricaCarreras.getPool().entrySet()) {
            if (entry.getValue().getNombre().equals(nombreCarrera)) {
                cbxCarrera.setSelectedItem(entry.getKey());
                break;
            }
        }
        actualizarPromedio();
        mostrarEstadoAcademico(seleccionado.getNombreEstado());
    }

    private void mostrarEstadoAcademico(String nombreEstado) {
        txtEstadoAcademico.setText(nombreEstado);
        switch (nombreEstado) {
            case "Activo":
                txtEstadoAcademico.setForeground(new Color(76, 175, 80));
                break;
            case "Suspendido":
                txtEstadoAcademico.setForeground(new Color(255, 152, 0));
                break;
            case "Egresado":
                txtEstadoAcademico.setForeground(new Color(171, 71, 188));
                break;
            case "Retirado":
                txtEstadoAcademico.setForeground(new Color(239, 83, 80));
                break;
            default:
                txtEstadoAcademico.setForeground(UIManager.getColor("TextField.foreground"));
        }
    }

    private void actualizarPromedio() {
        try {
            double notaP1 = leerNota(txtNotaP1, "Nota P1");
            double notaP2 = leerNota(txtNotaP2, "Nota P2");
            double notaP3 = leerNota(txtNotaP3, "Nota P3");
            double promedio = Estudiante.calcularPromedio(notaP1, notaP2, notaP3);

            txtPromedio.setText(formatearNota(promedio));
            txtResultado.setText(Estudiante.determinarResultado(promedio));
            txtResultado.setForeground(promedio >= Estudiante.NOTA_APROBACION
                    ? new Color(76, 175, 80)
                    : new Color(239, 83, 80));
        } catch (Exception ex) {
            txtPromedio.setText("");
            txtResultado.setText("");
            txtResultado.setForeground(UIManager.getColor("TextField.foreground"));
        }
    }

    private double leerNota(JTextField campo, String nombre) throws Exception {
        String texto = campo.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            throw new Exception("La " + nombre + " es obligatoria.");
        }
        double nota;
        try {
            nota = Double.parseDouble(texto);
        } catch (NumberFormatException ex) {
            throw new Exception("La " + nombre + " debe ser un número decimal válido.");
        }
        if (Double.isNaN(nota) || Double.isInfinite(nota)
                || nota < Estudiante.NOTA_MINIMA || nota > Estudiante.NOTA_MAXIMA) {
            throw new Exception("La " + nombre + " debe estar entre 0 y 20.");
        }
        return nota;
    }

    private String formatearNota(double nota) {
        return String.format(Locale.US, "%.2f", nota);
    }

    private void limpiarFormulario() {
        txtId.setText("");
        txtApellidos.setText("");
        txtNombres.setText("");
        txtEmail.setText("");
        txtNotaP1.setText("");
        txtNotaP2.setText("");
        txtNotaP3.setText("");
        txtPromedio.setText("");
        txtResultado.setText("");
        txtResultado.setForeground(UIManager.getColor("TextField.foreground"));
        mostrarEstadoAcademico("Activo");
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
