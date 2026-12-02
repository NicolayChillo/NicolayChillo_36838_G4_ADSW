package presentacion;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import javax.swing.*;
import java.awt.*;

/**
 * Punto de entrada con interfaz gráfica moderna usando FlatLaf (Dark/Light).
 *
 * Mantiene intacto el MVC y los patrones estructurales y comportamentales:
 *  - Proxy: ProxyRepositorioEstudiante
 *  - Flyweight: FabricaCarreras / Carrera
 *  - Bridge: ReporteEstudiantes x FormatoSalida
 *  - Command: GestorComandos / ComandoEstudiante (Undo/Redo)
 *  - State: EstadoEstudiante (Activo, Suspendido, Egresado, Retirado)
 */
public class AppGUI {
    public static void main(String[] args) {
        // Configurar tema moderno FlatLaf (Dark Mode por defecto estilo VS Code / IntelliJ)
        try {
            // Estilos y bordes redondeados modernos
            UIManager.put("Button.arc", 14);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ScrollBar.showButtons", false);
            UIManager.put("ScrollBar.width", 12);
            UIManager.put("TabbedPane.tabHeight", 36);
            UIManager.put("TabbedPane.showTabSeparators", true);
            UIManager.put("TabbedPane.selectedBackground", new Color(45, 60, 90));
            UIManager.put("Table.rowHeight", 30);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.intercellSpacing", new Dimension(0, 1));

            FlatDarkLaf.setup();
        } catch (Exception ex) {
            System.err.println("No se pudo cargar FlatLaf: " + ex.getMessage());
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
        }

        SwingUtilities.invokeLater(() -> new VentanaPrincipal().iniciar());
    }
}
