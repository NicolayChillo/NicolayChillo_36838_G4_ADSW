package logica.comandos;

/**
 * PATRÓN COMMAND - Comando (Command).
 *
 * Encapsula una operación sobre estudiantes como un objeto autónomo,
 * permitiendo ejecutarla, deshacerla (Undo), rehacerla (Redo) y
 * registrarla en un historial.
 */
public interface ComandoEstudiante {
    boolean ejecutar() throws Exception;
    void deshacer() throws Exception;
    String getDescripcion();
}
