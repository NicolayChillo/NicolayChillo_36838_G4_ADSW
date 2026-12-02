package presentacion.mediador;

import logica.iterador.IteradorEstudiante;
import modelo.Estudiante;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * PATRON MEDIATOR (MODERATOR) - Colega concreto: TABLA.
 *
 * Este panel ya NO conoce al formulario ni a los paneles de patrones. Cuando
 * el usuario selecciona una fila o cambia un filtro, publica un evento al
 * mediador (SELECCIONAR / FILTRAR) y es el mediador quien decide que hacer.
 *
 * PATRON ITERATOR - La tabla se llena recorriendo un IteradorEstudiante, sin
 * recibir directamente la lista interna del repositorio.
 */
public class TablaEstudiantes extends JPanel implements ComponenteCrud {

    /** Filtros academicos disponibles para el recorrido con Iterator. */
    public enum Filtro {
        TODOS("Todos"),
        APROBADOS("Aprobados"),
        NO_APROBADOS("No aprobados");

        private final String etiqueta;

        Filtro(String etiqueta) { this.etiqueta = etiqueta; }

        @Override public String toString() { return etiqueta; }
    }

    private MediadorCrud mediador;

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"ID", "Apellidos", "Nombres", "Email",
                    "P1", "P2", "P3", "Promedio", "Resultado", "Edad", "Carrera"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modeloTabla);

    private final JComboBox<Filtro> cbxFiltro = new JComboBox<>(Filtro.values());
    private final JComboBox<String> cbxCarrera = new JComboBox<>(
            new String[]{"Todas", "SOF", "TI", "MEC", "ELE"});
    private final JTextField txtBusqueda = new JTextField(16);
    private final JLabel lblTotal = new JLabel("0 estudiante(s)");

    /** Estudiantes visibles en el orden en que los entrego el iterador. */
    private final List<Estudiante> visibles = new ArrayList<>();
    private boolean cargando = false;

    public TablaEstudiantes() {
        setLayout(new BorderLayout(6, 6));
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
        // Barra de filtros (Iterator): todos / aprobados / no aprobados,
        // por carrera y por texto.
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filtros.add(new JLabel("Filtro:"));
        filtros.add(cbxFiltro);
        filtros.add(new JLabel("Carrera:"));
        filtros.add(cbxCarrera);
        filtros.add(new JLabel("Buscar:"));
        filtros.add(txtBusqueda);
        txtBusqueda.putClientProperty("JTextField.placeholderText",
                "ID, nombre, email, resultado, promedio o carrera");
        JButton btnBuscar = new JButton("🔍");
        btnBuscar.setFocusPainted(false);
        btnBuscar.putClientProperty("JButton.buttonType", "roundRect");
        filtros.add(btnBuscar);
        filtros.add(lblTotal);

        filtros.setBorder(BorderFactory.createEmptyBorder(0, 4, 2, 4));

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] anchos = {100, 130, 130, 190, 55, 55, 55, 80, 95, 55, 150};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (cargando || e.getValueIsAdjusting()) {
                return;
            }
            int fila = tabla.getSelectedRow();
            if (fila >= 0 && fila < visibles.size()) {
                enviar(EventoCrud.SELECCIONAR, visibles.get(fila));
            }
        });

        cbxFiltro.addActionListener(e -> enviar(EventoCrud.FILTRAR, null));
        cbxCarrera.addActionListener(e -> enviar(EventoCrud.FILTRAR, null));
        btnBuscar.addActionListener(e -> enviar(EventoCrud.FILTRAR, null));
        txtBusqueda.addActionListener(e -> enviar(EventoCrud.FILTRAR, null));

        // Busqueda reactiva: se filtra mientras el usuario escribe.
        txtBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { enviar(EventoCrud.FILTRAR, null); }
            @Override public void removeUpdate(DocumentEvent e) { enviar(EventoCrud.FILTRAR, null); }
            @Override public void changedUpdate(DocumentEvent e) { enviar(EventoCrud.FILTRAR, null); }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(titulado("Estudiantes Registrados (Iterator)"));

        add(filtros, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    /**
     * Llena la tabla consumiendo el iterador entregado por el mediador.
     * El panel no sabe si el iterador filtra aprobados, carreras o texto.
     */
    public void mostrar(IteradorEstudiante iterador) {
        cargando = true;
        try {
            modeloTabla.setRowCount(0);
            visibles.clear();
            while (iterador.tieneSiguiente()) {
                Estudiante e = iterador.siguiente();
                visibles.add(e);
                modeloTabla.addRow(new Object[]{
                        e.getId(), e.getApellidos(), e.getNombres(), e.getEmail(),
                        formatearNota(e.getNotaP1()), formatearNota(e.getNotaP2()),
                        formatearNota(e.getNotaP3()), e.getPromedioFormateado(),
                        e.getResultado(), e.getEdad(), e.getCarrera().getNombre()
                });
            }
            tabla.clearSelection();
            lblTotal.setText(visibles.size() + " estudiante(s)");
        } finally {
            cargando = false;
        }
    }

    public Filtro getFiltro() {
        Filtro f = (Filtro) cbxFiltro.getSelectedItem();
        return f == null ? Filtro.TODOS : f;
    }

    /** @return codigo de carrera seleccionado, o null si es "Todas". */
    public String getCarreraFiltro() {
        String c = (String) cbxCarrera.getSelectedItem();
        return (c == null || c.equals("Todas")) ? null : c;
    }

    public String getBusqueda() {
        return txtBusqueda.getText().trim();
    }

    /** Cantidad de estudiantes que el ultimo iterador entrego a la tabla. */
    public int getTotalVisibles() {
        return visibles.size();
    }

    /** Selecciona el filtro academico (util para pruebas y navegacion). */
    public void setFiltro(Filtro filtro) {
        cbxFiltro.setSelectedItem(filtro);
    }

    /** Selecciona la carrera del filtro; null equivale a "Todas". */
    public void setCarreraFiltro(String codigoCarrera) {
        cbxCarrera.setSelectedItem(codigoCarrera == null ? "Todas" : codigoCarrera);
    }

    /** Escribe el texto de busqueda del filtro. */
    public void setBusqueda(String texto) {
        txtBusqueda.setText(texto == null ? "" : texto);
    }

    public void limpiarSeleccion() {
        cargando = true;
        tabla.clearSelection();
        cargando = false;
    }

    private String formatearNota(double nota) {
        return String.format(Locale.US, "%.2f", nota);
    }

    private TitledBorder titulado(String t) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(4, 4, 4, 4),
                t, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12));
    }
}
