package presentacion.mediador;

import modelo.Estudiante;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.Locale;

/**
 * PATRON MEDIATOR (MODERATOR) - Colega concreto: FORMULARIO.
 *
 * Este panel ya NO conoce a ControlEstudiante, ni a la tabla, ni a los paneles
 * de bitacora/Flyweight. Solo captura datos y publica eventos al mediador:
 *
 *   REGISTRAR / ACTUALIZAR / ELIMINAR / LIMPIAR
 *
 * El mediador es quien decide que operacion ejecutar y que companeros deben
 * refrescarse despues.
 */
public class FormularioEstudiantes extends JPanel implements ComponenteCrud {

    private MediadorCrud mediador;

    // Campos CRUD
    private final JTextField txtId = new JTextField(12);
    private final JTextField txtApellidos = new JTextField(18);
    private final JTextField txtNombres = new JTextField(18);
    private final JTextField txtEmail = new JTextField(20);
    private final JSpinner spnEdad = new JSpinner(new SpinnerNumberModel(20, 1, 120, 1));
    private final JComboBox<String> cbxCarrera = new JComboBox<>(
            new String[]{"SOF", "TI", "MEC", "ELE"});

    // Notas y campos calculados (no editables)
    private final JTextField txtNotaP1 = new JTextField(6);
    private final JTextField txtNotaP2 = new JTextField(6);
    private final JTextField txtNotaP3 = new JTextField(6);
    private final JTextField txtPromedio = new JTextField(8);
    private final JTextField txtResultado = new JTextField(10);

    public FormularioEstudiantes() {
        setLayout(new BorderLayout(10, 10));
        initComponents();
    }

    @Override
    public void setMediador(MediadorCrud mediador) {
        this.mediador = mediador;
    }

    @Override
    public MediadorCrud getMediador() {
        return mediador;
    }

    private void initComponents() {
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

        // Recalcular promedio/resultado mientras se escriben las notas
        DocumentListener recalculo = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarPromedio(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarPromedio(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarPromedio(); }
        };
        txtNotaP1.getDocument().addDocumentListener(recalculo);
        txtNotaP2.getDocument().addDocumentListener(recalculo);
        txtNotaP3.getDocument().addDocumentListener(recalculo);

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
        fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 4;
        gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel nota = new JLabel(
                "<html><i>💡 Iterator: la tabla y los reportes recorren con tieneSiguiente()/siguiente()."
                + "  ·  Mediator: formulario, tabla y paneles se coordinan mediante el moderador.</i></html>");
        nota.setForeground(Color.GRAY);
        nota.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        campos.add(nota, gbc);

        // Botones de accion: solo publican eventos al mediador
        JPanel botones = new JPanel(new GridLayout(4, 1, 6, 8));
        botones.setBorder(titulado("Operaciones"));

        JButton btnAgregar = boton("➕  Registrar", new Color(46, 125, 50));
        JButton btnActualizar = boton("✏  Actualizar", new Color(25, 118, 210));
        JButton btnEliminar = boton("🗑  Eliminar", new Color(198, 40, 40));
        JButton btnLimpiar = boton("✖  Limpiar", new Color(100, 100, 100));

        btnAgregar.addActionListener(e -> enviar(EventoCrud.REGISTRAR, null));
        btnActualizar.addActionListener(e -> enviar(EventoCrud.ACTUALIZAR, null));
        btnEliminar.addActionListener(e -> enviar(EventoCrud.ELIMINAR, null));
        btnLimpiar.addActionListener(e -> enviar(EventoCrud.LIMPIAR, null));

        btnAgregar.setToolTipText("RF-01: el mediador valida, el Proxy autoriza y Flyweight asigna la Carrera.");
        btnActualizar.setToolTipText("RF-02: modifica datos manteniendo el ID inalterable.");
        btnEliminar.setToolTipText("RF-03: solo permitido para rol ADMINISTRADOR.");

        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        add(campos, BorderLayout.CENTER);
        add(botones, BorderLayout.EAST);
    }

    /**
     * Lee y valida el formato de los campos del formulario.
     * Lanza excepcion si algun dato numerico es invalido; las reglas de
     * negocio completas las sigue validando ControlEstudiante.
     */
    public DatosFormulario leerDatos() throws Exception {
        String id = txtId.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String nombres = txtNombres.getText().trim();
        String email = txtEmail.getText().trim();
        double notaP1 = leerNota(txtNotaP1, "Nota P1");
        double notaP2 = leerNota(txtNotaP2, "Nota P2");
        double notaP3 = leerNota(txtNotaP3, "Nota P3");
        int edad = (int) spnEdad.getValue();
        String carrera = (String) cbxCarrera.getSelectedItem();
        return new DatosFormulario(id, apellidos, nombres, email,
                notaP1, notaP2, notaP3, edad, carrera);
    }

    /** Carga en el formulario el estudiante seleccionado en la tabla. */
    public void cargar(Estudiante e) {
        txtId.setText(e.getId());
        txtApellidos.setText(e.getApellidos());
        txtNombres.setText(e.getNombres());
        txtEmail.setText(e.getEmail());
        txtNotaP1.setText(formatearNota(e.getNotaP1()));
        txtNotaP2.setText(formatearNota(e.getNotaP2()));
        txtNotaP3.setText(formatearNota(e.getNotaP3()));
        spnEdad.setValue(e.getEdad());
        if (e.getCarrera() != null) {
            cbxCarrera.setSelectedItem(e.getCarrera().getCodigo());
        }
        actualizarPromedio();
    }

    public String getId() {
        return txtId.getText().trim();
    }

    /** Limpia todos los campos y deja el formulario listo para un nuevo registro. */
    public void limpiar() {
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
        spnEdad.setValue(20);
        cbxCarrera.setSelectedIndex(0);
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
