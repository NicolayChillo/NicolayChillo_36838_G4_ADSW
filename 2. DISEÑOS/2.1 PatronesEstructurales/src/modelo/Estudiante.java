package modelo;

/**
 * Contexto del patron FLYWEIGHT.
 *
 * Guarda el ESTADO EXTRINSECO (id, nombre, edad), unico por estudiante,
 * y una REFERENCIA al flyweight Carrera, que es compartido.
 */
public class Estudiante {
    private String id;
    private String nombre;
    private int edad;
    private Carrera carrera; // referencia compartida (Flyweight)

    public Estudiante(String id, String nombre, int edad, Carrera carrera) {
        this.id = id;
        this.nombre = nombre;
        this.edad = edad;
        this.carrera = carrera;
    }

    /**
     * Constructor de compatibilidad con la version MVC + Repositorio (2.0),
     * que no manejaba carreras. Asigna la carrera por defecto para que la
     * referencia Flyweight nunca sea nula.
     */
    public Estudiante(String id, String nombre, int edad) {
        this(id, nombre, edad, FabricaCarreras.obtenerCarrera("SOF"));
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public Carrera getCarrera() { return carrera; }
    public void setCarrera(Carrera carrera) { this.carrera = carrera; }

    @Override
    public String toString() {
        return "ID: " + id + " | Nombre: " + nombre + " | Edad: " + edad + " | Carrera: " + carrera;
    }
}
