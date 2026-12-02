package modelo.estados;

/**
 * PATRÓN STATE - Estado Concreto: Egresado.
 *
 * Estado terminal: el estudiante culminó sus estudios con promedio aprobatorio.
 * No admite modificaciones ni nuevas transiciones.
 */
public class EstadoEgresado extends EstadoBaseEstudiante {

    @Override
    public String getNombre() {
        return "Egresado";
    }

    @Override
    public String getDescripcion() {
        return "Estudiante graduado (estado final); registro académico cerrado.";
    }

    @Override
    public boolean puedeEditarDatos() {
        return false;
    }
}
