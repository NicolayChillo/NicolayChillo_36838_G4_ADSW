package presentacion;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import logica.ControlEstudiante;
import modelo.Rol;
import presentacion.mediador.EventoCrud;
import presentacion.mediador.EstadoVista;
import presentacion.mediador.FormularioEstudiantes;
import presentacion.mediador.MediadorCrud;
import presentacion.mediador.MediadorVentana;
import presentacion.mediador.TablaEstudiantes;

import javax.swing.*;
import java.awt.*;

/**
 * Ventana principal moderna con soporte de temas FlatLaf (Dark / Light).
 *
 * Arquitectura MVC + patrones:
 *  - Modelo:      Estudiante, Carrera, FabricaCarreras
 *  - Logica:      ControlEstudiante, CatalogoEstudiantes (Iterator)
 *  - Vista:       FormularioEstudiantes, TablaEstudiantes, paneles
 *  - Mediador:    MediadorVentana coordina los colegas de la vista
 *  - Estructurales: Proxy (permisos/bitacora), Flyweight (carreras), Bridge (reportes)
 *
 * Esta ventana ya NO contiene la logica CRUD ni refresca componentes de forma
 * directa: solo construye la UI y delega los eventos al mediador.
 */
public class VentanaPrincipal extends JFrame implements EstadoVista {

    private ControlEstudiante control;
    private boolean esModoOscuro = true;

    // Colegas coordinados por el mediador
    private FormularioEstudiantes formulario;
    private TablaEstudiantes tablaPanel;
    private PanelReporte panelReporte;
    private PanelFlyweight panelFlyweight;
    private PanelBitacora panelBitacora;
    private MediadorCrud mediador;

    // Barra de estado
    private final JLabel lblEstado = new JLabel(" Sistema listo.");
    private final JLabel lblRol = new JLabel();
    private final JButton btnTema = new JButton("☀ Modo Claro");

    public VentanaPrincipal() {
        super("Gestión de Estudiantes — Iterator · Mediator · Proxy · Flyweight · Bridge");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 700));
    }

    public void iniciar() {
        VentanaLogin login = new VentanaLogin(null);
        login.setVisible(true);
        Rol rol = login.getRolSeleccionado();
        if (rol == null) {
            System.exit(0);
        }

        control = new ControlEstudiante(rol);

        // Colegas de la vista
        formulario = new FormularioEstudiantes();
        tablaPanel = new TablaEstudiantes();
        panelReporte = new PanelReporte(control);
        panelFlyweight = new PanelFlyweight(control);
        panelBitacora = new PanelBitacora(control);

        // PATRON MEDIATOR: un unico coordinador para todos los colegas
        MediadorVentana mediadorConcreto = new MediadorVentana(
                control, formulario, tablaPanel,
                panelBitacora, panelFlyweight, this, this);
        this.mediador = mediadorConcreto;

        initUI();
        actualizarSesion(rol);
        mediadorConcreto.inicializar();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout());
        add(crearBarraSuperior(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("📋  Gestión CRUD", crearPanelCrud());
        tabs.addTab("📊  Reportes (Bridge)", panelReporte);
        tabs.addTab("🔗  Pool Flyweight", panelFlyweight);
        tabs.addTab("🛡  Bitácora (Proxy)", panelBitacora);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addChangeListener(e -> {
            if (mediador == null) return;
            int idx = tabs.getSelectedIndex();
            if (idx == 2) mediador.notificar(null, EventoCrud.REFRESCAR_FLYWEIGHT, null);
            if (idx == 3) mediador.notificar(null, EventoCrud.REFRESCAR_BITACORA, null);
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
        JLabel lblSub = new JLabel("|   MVC + Iterator · Mediator · Proxy · Flyweight · Bridge");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        pnlIzq.add(lblTitulo);
        pnlIzq.add(lblSub);

        JPanel pnlDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlDer.setOpaque(false);

        btnTema.setFocusPainted(false);
        btnTema.putClientProperty("JButton.buttonType", "roundRect");
        btnTema.addActionListener(e -> alternarTema());

        JButton btnCambiarRol = new JButton("🔄 Cambiar Rol");
        btnCambiarRol.setFocusPainted(false);
        btnCambiarRol.putClientProperty("JButton.buttonType", "roundRect");
        btnCambiarRol.addActionListener(e -> {
            if (mediador != null) mediador.notificar(null, EventoCrud.CAMBIAR_ROL, null);
        });

        pnlDer.add(btnTema);
        pnlDer.add(btnCambiarRol);

        barra.add(pnlIzq, BorderLayout.WEST);
        barra.add(pnlDer, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearPanelCrud() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(formulario, BorderLayout.NORTH);
        panel.add(tablaPanel, BorderLayout.CENTER);
        return panel;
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

    // ------------------------------------------------------------------
    // PATRON MEDIATOR - EstadoVista
    // El mediador informa por esta interfaz; la ventana solo pinta el estado.
    // ------------------------------------------------------------------

    @Override
    public void mostrarEstado(String mensaje, Color color) {
        lblEstado.setText(" " + mensaje);
        lblEstado.setForeground(color);
    }

    @Override
    public boolean confirmar(String mensaje, String titulo) {
        int opcion = JOptionPane.showConfirmDialog(this, mensaje, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return opcion == JOptionPane.YES_OPTION;
    }

    @Override
    public void actualizarSesion(Rol rol) {
        lblRol.setText("  Sesión: [" + rol + "]  ");
        lblRol.setForeground(rol == Rol.ADMINISTRADOR
                ? new Color(76, 175, 80)
                : new Color(66, 165, 245));
        lblRol.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }
}
