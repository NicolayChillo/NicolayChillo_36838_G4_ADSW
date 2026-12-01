package modelo;

/**
 * PATRON FLYWEIGHT - Flyweight concreto.
 *
 * Contiene el ESTADO INTRINSECO (compartido e inmutable) de una carrera:
 * codigo, nombre, facultad y modalidad. Una misma instancia es compartida
 * por todos los estudiantes que pertenecen a esa carrera, en lugar de que
 * cada estudiante tenga su propia copia de estos datos.
 */
public final class Carrera {
    private final String codigo;
    private final String nombre;
    private final String facultad;
    private final String modalidad;

    // Constructor de paquete: solo la FabricaCarreras puede crear instancias
    Carrera(String codigo, String nombre, String facultad, String modalidad) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.facultad = facultad;
        this.modalidad = modalidad;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getFacultad() { return facultad; }
    public String getModalidad() { return modalidad; }

    /**
     * Operacion del flyweight: recibe el ESTADO EXTRINSECO (datos propios
     * del estudiante) desde el exterior y lo combina con el intrinseco.
     */
    public String describir(String idEstudiante, String nombreEstudiante) {
        return nombreEstudiante + " (" + idEstudiante + ") pertenece a " + nombre
                + " - " + facultad + " [" + modalidad + "]";
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
