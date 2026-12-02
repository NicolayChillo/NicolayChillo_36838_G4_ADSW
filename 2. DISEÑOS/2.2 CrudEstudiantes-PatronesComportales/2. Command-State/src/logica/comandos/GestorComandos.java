package logica.comandos;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * PATRÓN COMMAND - Invocador (Invoker).
 *
 * Administra la ejecución de comandos CRUD y de cambio de estado, manteniendo
 * pilas independientes para Deshacer (Undo) y Rehacer (Redo), además de un
 * historial legible de todas las acciones realizadas.
 */
public class GestorComandos {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Deque<ComandoEstudiante> pilaDeshacer = new ArrayDeque<>();
    private final Deque<ComandoEstudiante> pilaRehacer = new ArrayDeque<>();
    private final List<String> historial = new ArrayList<>();

    public boolean ejecutar(ComandoEstudiante comando) throws Exception {
        boolean ejecutado = comando.ejecutar();
        if (ejecutado) {
            pilaDeshacer.push(comando);
            pilaRehacer.clear();
            registrar("EJECUTADO", comando.getDescripcion());
        }
        return ejecutado;
    }

    public String deshacer() throws Exception {
        if (pilaDeshacer.isEmpty()) {
            throw new IllegalStateException("No hay operaciones disponibles para deshacer.");
        }
        ComandoEstudiante comando = pilaDeshacer.peek();
        comando.deshacer();
        pilaDeshacer.pop();
        pilaRehacer.push(comando);
        registrar("DESHECHO", comando.getDescripcion());
        return comando.getDescripcion();
    }

    public String rehacer() throws Exception {
        if (pilaRehacer.isEmpty()) {
            throw new IllegalStateException("No hay operaciones disponibles para rehacer.");
        }
        ComandoEstudiante comando = pilaRehacer.peek();
        comando.ejecutar();
        pilaRehacer.pop();
        pilaDeshacer.push(comando);
        registrar("REHECHO", comando.getDescripcion());
        return comando.getDescripcion();
    }

    public boolean puedeDeshacer() {
        return !pilaDeshacer.isEmpty();
    }

    public boolean puedeRehacer() {
        return !pilaRehacer.isEmpty();
    }

    public String getDescripcionDeshacer() {
        return pilaDeshacer.isEmpty() ? null : pilaDeshacer.peek().getDescripcion();
    }

    public String getDescripcionRehacer() {
        return pilaRehacer.isEmpty() ? null : pilaRehacer.peek().getDescripcion();
    }

    public int getTotalDeshacer() {
        return pilaDeshacer.size();
    }

    public int getTotalRehacer() {
        return pilaRehacer.size();
    }

    public List<String> getHistorial() {
        return Collections.unmodifiableList(historial);
    }

    private void registrar(String tipo, String detalle) {
        historial.add("[" + LocalTime.now().format(HORA) + "] "
                + String.format("%-10s", tipo) + "| " + detalle);
    }
}
