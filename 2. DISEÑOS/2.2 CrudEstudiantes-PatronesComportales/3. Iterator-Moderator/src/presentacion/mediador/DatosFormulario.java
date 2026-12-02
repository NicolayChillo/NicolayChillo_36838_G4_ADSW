package presentacion.mediador;

/**
 * DTO que transporta los datos capturados en el formulario.
 *
 * El formulario lo construye; el mediador lo recibe y lo envia al control.
 * Asi el colega Formulario no necesita conocer a ControlEstudiante y el
 * mediador no necesita leer campo por campo los componentes Swing.
 */
public record DatosFormulario(
        String id,
        String apellidos,
        String nombres,
        String email,
        double notaP1,
        double notaP2,
        double notaP3,
        int edad,
        String carrera) {
}
