package presentacion;

import logica.ControlEstudiante;
import modelo.Carrera;
import modelo.Estudiante;
import modelo.FabricaCarreras;
import modelo.Rol;
import modelo.estados.TransicionEstado;
import presentacion.reportes.FormatoCSV;
import presentacion.reportes.FormatoJSON;
import presentacion.reportes.FormatoPDF;
import presentacion.reportes.FormatoSalida;
import presentacion.reportes.FormatoTabla;
import presentacion.reportes.ReporteCompleto;
import presentacion.reportes.ReporteEstudiantes;
import presentacion.reportes.ReporteResumido;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Capa de presentacion (Vista) - CRUD de estudiantes con patrones
 * estructurales (Proxy, Bridge, Flyweight) y comportamentales (Command, State).
 */
public class PruebaCrudEstudiantes {
    private static ControlEstudiante control;
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        control = new ControlEstudiante(seleccionarRol());
        int opcion = 0;

        do {
            System.out.println("\n==================================================");
            System.out.println("  CRUD ESTUDIANTES - PATRONES DE DISEÑO");
            System.out.println("  Rol actual: " + control.getRol());
            System.out.println("==================================================");
            System.out.println("1.  [RF-01] Registrar estudiante");
            System.out.println("2.  [RF-04] Listar estudiantes (Bridge: reporte + formato)");
            System.out.println("3.  [RF-02] Actualizar estudiante (ID no editable)");
            System.out.println("4.  [RF-03] Eliminar estudiante");
            System.out.println("5.  [STATE] Cambiar estado académico (Activo/Suspendido/Egresado/Retirado)");
            System.out.println("6.  [COMMAND] Deshacer última operación (Undo)");
            System.out.println("7.  [COMMAND] Rehacer operación (Redo)");
            System.out.println("8.  [COMMAND] Ver historial de comandos");
            System.out.println("9.  [PROXY] Ver bitácora de accesos");
            System.out.println("10. [FLYWEIGHT] Ver pool de carreras compartidas");
            System.out.println("11. [PROXY] Cambiar rol de usuario");
            System.out.println("12. Salir");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());
                switch (opcion) {
                    case 1:  onAgregar(); break;
                    case 2:  onListar(); break;
                    case 3:  onActualizar(); break;
                    case 4:  onEliminar(); break;
                    case 5:  onCambiarEstado(); break;
                    case 6:  onDeshacer(); break;
                    case 7:  onRehacer(); break;
                    case 8:  onHistorialComandos(); break;
                    case 9:  onBitacora(); break;
                    case 10: onFlyweight(); break;
                    case 11: control.cambiarRol(seleccionarRol()); break;
                    case 12: System.out.println("Saliendo del sistema..."); break;
                    default: System.out.println("[!] Opción inválida. Intente de nuevo.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] Error: Debe ingresar un número del 1 al 12.");
            }
        } while (opcion != 12);
    }

    private static Rol seleccionarRol() {
        while (true) {
            System.out.println("\n--- INICIO DE SESIÓN ---");
            System.out.println("1. ADMINISTRADOR (lectura y escritura)");
            System.out.println("2. CONSULTA (solo lectura)");
            System.out.print("Seleccione su rol: ");
            String r = scanner.nextLine().trim();
            if (r.equals("1")) return Rol.ADMINISTRADOR;
            if (r.equals("2")) return Rol.CONSULTA;
            System.out.println("[!] Rol inválido.");
        }
    }

    // RF-01: Registrar
    private static void onAgregar() {
        System.out.println("\n--- [RF-01] REGISTRAR ESTUDIANTE ---");
        try {
            System.out.print("Ingrese ID: ");
            String id = scanner.nextLine();
            System.out.print("Ingrese Apellidos: ");
            String apellidos = scanner.nextLine();
            System.out.print("Ingrese Nombres: ");
            String nombres = scanner.nextLine();
            System.out.print("Ingrese Email (usuario@dominio): ");
            String email = scanner.nextLine();
            double notaP1 = leerNota("Nota P1");
            double notaP2 = leerNota("Nota P2");
            double notaP3 = leerNota("Nota P3");
            System.out.print("Ingrese Edad: ");
            int edad = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Ingrese código de Carrera " + FabricaCarreras.getCodigosDisponibles() + ": ");
            String carrera = scanner.nextLine();

            control.agregarEstudiante(id, apellidos, nombres, email,
                    notaP1, notaP2, notaP3, edad, carrera);
            System.out.println("[OK] Estudiante registrado exitosamente.");
        } catch (NumberFormatException e) {
            System.out.println("[ERROR DE VALIDACIÓN]: La edad y las notas deben ser numéricas.");
        } catch (SecurityException ex) {
            System.out.println("[PROXY]: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("[ERROR DE VALIDACIÓN]: " + ex.getMessage());
        }
    }

    private static double leerNota(String etiqueta) {
        System.out.print("Ingrese " + etiqueta + " (0-20): ");
        return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
    }

    // RF-04: Listar usando el patron Bridge
    private static void onListar() {
        System.out.println("\n--- [RF-04] LISTA DE ESTUDIANTES ---");
        List<Estudiante> lista = control.listarTodos();
        if (lista.isEmpty()) {
            System.out.println("No hay estudiantes registrados.");
            return;
        }
        System.out.print("Tipo de reporte (1=Completo, 2=Resumido): ");
        String tipo = scanner.nextLine().trim();
        System.out.print("Formato (1=Tabla, 2=CSV, 3=JSON, 4=PDF): ");
        String fmt = scanner.nextLine().trim();

        // Se elige el IMPLEMENTADOR (formato)...
        FormatoSalida formato;
        switch (fmt) {
            case "2": formato = new FormatoCSV(); break;
            case "3": formato = new FormatoJSON(); break;
            case "4": formato = new FormatoPDF(); break;
            default:  formato = new FormatoTabla();
        }
        // ...y la ABSTRACCION (reporte) de forma independiente: Bridge
        ReporteEstudiantes reporte = tipo.equals("2")
                ? new ReporteResumido(formato)
                : new ReporteCompleto(formato);

        System.out.println(reporte.generar(lista));
    }

    // RF-02: Actualizar (Mantiene el ID intacto)
    private static void onActualizar() {
        System.out.println("\n--- [RF-02] ACTUALIZAR ESTUDIANTE ---");
        try {
            System.out.print("Ingrese el ID del estudiante a modificar: ");
            String id = scanner.nextLine();
            System.out.println("Editando estudiante con ID fijo: [" + id + "] (El ID no se puede modificar)");
            System.out.print("Ingrese nuevos Apellidos: ");
            String apellidos = scanner.nextLine();
            System.out.print("Ingrese nuevos Nombres: ");
            String nombres = scanner.nextLine();
            System.out.print("Ingrese nuevo Email (usuario@dominio): ");
            String email = scanner.nextLine();
            double notaP1 = leerNota("Nota P1");
            double notaP2 = leerNota("Nota P2");
            double notaP3 = leerNota("Nota P3");
            System.out.print("Ingrese nueva Edad: ");
            int edad = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Ingrese código de Carrera " + FabricaCarreras.getCodigosDisponibles() + ": ");
            String carrera = scanner.nextLine();

            if (control.actualizarEstudiante(id, apellidos, nombres, email,
                    notaP1, notaP2, notaP3, edad, carrera)) {
                System.out.println("[OK] Datos actualizados correctamente manteniendo el ID " + id + ".");
            } else {
                System.out.println("[!] No existe un estudiante con ID " + id + ".");
            }
        } catch (NumberFormatException e) {
            System.out.println("[ERROR DE VALIDACIÓN]: La edad y las notas deben ser numéricas.");
        } catch (SecurityException ex) {
            System.out.println("[PROXY]: " + ex.getMessage());
        } catch (IllegalStateException ex) {
            System.out.println("[STATE]: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("[ERROR]: " + ex.getMessage());
        }
    }

    // RF-03: Eliminar
    private static void onEliminar() {
        System.out.println("\n--- [RF-03] ELIMINAR ESTUDIANTE ---");
        try {
            System.out.print("Ingrese el ID del estudiante a eliminar: ");
            String id = scanner.nextLine();
            if (control.eliminarEstudiante(id)) {
                System.out.println("[OK] Estudiante eliminado correctamente.");
            } else {
                System.out.println("[!] No existe un estudiante con ID " + id + ".");
            }
        } catch (SecurityException ex) {
            System.out.println("[PROXY]: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("[ERROR]: " + ex.getMessage());
        }
    }

    // State: cambiar estado academico
    private static void onCambiarEstado() {
        System.out.println("\n--- [STATE] CAMBIAR ESTADO ACADÉMICO ---");
        try {
            System.out.print("Ingrese el ID del estudiante: ");
            String id = scanner.nextLine();
            System.out.println("Transiciones disponibles:");
            System.out.println("1. Activar / Reactivar");
            System.out.println("2. Suspender");
            System.out.println("3. Graduar (Egresado)");
            System.out.println("4. Retirar");
            System.out.print("Seleccione una transición: ");
            String op = scanner.nextLine().trim();

            TransicionEstado transicion;
            switch (op) {
                case "1": transicion = TransicionEstado.ACTIVAR;   break;
                case "2": transicion = TransicionEstado.SUSPENDER; break;
                case "3": transicion = TransicionEstado.GRADUAR;   break;
                case "4": transicion = TransicionEstado.RETIRAR;   break;
                default:
                    System.out.println("[!] Transición inválida.");
                    return;
            }
            String nuevoEstado = control.cambiarEstadoEstudiante(id, transicion);
            System.out.println("[OK] Estado actualizado a: " + nuevoEstado);
        } catch (SecurityException ex) {
            System.out.println("[PROXY]: " + ex.getMessage());
        } catch (IllegalStateException ex) {
            System.out.println("[STATE]: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("[ERROR]: " + ex.getMessage());
        }
    }

    // Command: Undo / Redo / Historial
    private static void onDeshacer() {
        System.out.println("\n--- [COMMAND] DESHACER ---");
        try {
            System.out.println("[OK] Deshecho: " + control.deshacer());
        } catch (SecurityException ex) {
            System.out.println("[PROXY]: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("[COMMAND]: " + ex.getMessage());
        }
    }

    private static void onRehacer() {
        System.out.println("\n--- [COMMAND] REHACER ---");
        try {
            System.out.println("[OK] Rehecho: " + control.rehacer());
        } catch (SecurityException ex) {
            System.out.println("[PROXY]: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("[COMMAND]: " + ex.getMessage());
        }
    }

    private static void onHistorialComandos() {
        System.out.println("\n--- [COMMAND] HISTORIAL DE COMANDOS ---");
        List<String> historial = control.obtenerHistorialComandos();
        if (historial.isEmpty()) {
            System.out.println("Sin comandos ejecutados todavía.");
            return;
        }
        for (String linea : historial) System.out.println(linea);
    }

    // Proxy: bitacora
    private static void onBitacora() {
        System.out.println("\n--- [PROXY] BITÁCORA DE ACCESOS ---");
        List<String> log = control.obtenerBitacora();
        if (log.isEmpty()) {
            System.out.println("Sin registros todavía.");
        }
        for (String linea : log) System.out.println(linea);
    }

    // Flyweight: estadisticas del pool
    private static void onFlyweight() {
        System.out.println("\n--- [FLYWEIGHT] POOL DE CARRERAS ---");
        for (Map.Entry<String, Carrera> e : FabricaCarreras.getPool().entrySet()) {
            System.out.println(e.getKey() + " -> " + e.getValue().getNombre()
                    + " | objeto @" + Integer.toHexString(System.identityHashCode(e.getValue())));
        }
        List<Estudiante> lista = control.listarTodos();
        System.out.println("Estudiantes registrados        : " + lista.size());
        System.out.println("Solicitudes a la fábrica       : " + FabricaCarreras.getSolicitudes());
        System.out.println("Objetos Carrera realmente creados: " + FabricaCarreras.getInstanciasCreadas());
        System.out.println("Estudiantes y su carrera compartida:");
        for (Estudiante e : lista) {
            System.out.println("  " + e.getCarrera().describir(e.getId(), e.getNombreCompleto())
                    + " -> @" + Integer.toHexString(System.identityHashCode(e.getCarrera())));
        }
    }
}
