package modelo;

import modelo.estados.EstadoActivo;
import modelo.estados.EstadoEstudiante;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Contexto de los patrones FLYWEIGHT y STATE.
 *
 * - FLYWEIGHT: Guarda el ESTADO EXTRINSECO (datos propios de cada estudiante) y una
 *   REFERENCIA al flyweight Carrera, que es compartido entre estudiantes.
 * - STATE: Mantiene una referencia a EstadoEstudiante que define si los datos son
 *   editables y qué transiciones académicas (Activo, Suspendido, Egresado, Retirado)
 *   son válidas en cada momento.
 *
 * Reglas del modelo:
 *  - ID: obligatorio y unico (la unicidad la valida ControlEstudiante).
 *  - apellidos, nombres y email: obligatorios.
 *  - email: formato valido usuario@dominio.
 *  - notaP1, notaP2, notaP3: decimales obligatorios entre 0 y 20.
 *  - promedio: (notaP1 + notaP2 + notaP3) / 3, calculado con 2 decimales.
 *    El usuario no lo edita.
 *  - resultado: "Aprobado" si promedio >= 14; "No aprobado" en caso contrario.
 */
public class Estudiante {
    public static final double NOTA_MINIMA = 0.0;
    public static final double NOTA_MAXIMA = 20.0;
    public static final double NOTA_APROBACION = 14.0;

    private String id;
    private String apellidos;
    private String nombres;
    private String email;
    private double notaP1;
    private double notaP2;
    private double notaP3;
    private int edad;
    private Carrera carrera; // referencia compartida (Flyweight)
    private EstadoEstudiante estado; // estado actual (State)

    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3,
                      int edad, Carrera carrera) {
        this(id, apellidos, nombres, email, notaP1, notaP2, notaP3, edad, carrera, new EstadoActivo());
    }

    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3,
                      int edad, Carrera carrera, EstadoEstudiante estado) {
        this.id = id;
        this.apellidos = apellidos;
        this.nombres = nombres;
        this.email = email;
        this.notaP1 = notaP1;
        this.notaP2 = notaP2;
        this.notaP3 = notaP3;
        this.edad = edad;
        this.carrera = carrera;
        this.estado = estado != null ? estado : new EstadoActivo();
    }

    /** Constructor de copia para instantáneas seguras (usado por el patrón Command). */
    public Estudiante(Estudiante otro) {
        this(otro.id, otro.apellidos, otro.nombres, otro.email,
                otro.notaP1, otro.notaP2, otro.notaP3,
                otro.edad, otro.carrera, otro.estado);
    }

    /**
     * Constructor de compatibilidad con la version anterior de un solo campo
     * "nombre". Asigna valores por defecto a los nuevos campos.
     */
    public Estudiante(String id, String nombre, int edad, Carrera carrera) {
        this(id, "", nombre, "sin-correo@dominio", 0, 0, 0, edad, carrera);
    }

    /**
     * Constructor de compatibilidad con la version MVC + Repositorio (2.0),
     * que no manejaba carreras. Asigna la carrera por defecto para que la
     * referencia Flyweight nunca sea nula.
     */
    public Estudiante(String id, String nombre, int edad) {
        this(id, nombre, edad, FabricaCarreras.obtenerCarrera("SOF"));
    }

    /**
     * Calcula el promedio de las tres notas con 2 decimales (redondeo HALF_UP).
     */
    public static double calcularPromedio(double notaP1, double notaP2, double notaP3) {
        BigDecimal suma = BigDecimal.valueOf(notaP1)
                .add(BigDecimal.valueOf(notaP2))
                .add(BigDecimal.valueOf(notaP3));
        return suma.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * Determina el resultado academico a partir del promedio.
     */
    public static String determinarResultado(double promedio) {
        return promedio >= NOTA_APROBACION ? "Aprobado" : "No aprobado";
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public double getNotaP1() { return notaP1; }
    public void setNotaP1(double notaP1) { this.notaP1 = notaP1; }
    public double getNotaP2() { return notaP2; }
    public void setNotaP2(double notaP2) { this.notaP2 = notaP2; }
    public double getNotaP3() { return notaP3; }
    public void setNotaP3(double notaP3) { this.notaP3 = notaP3; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public Carrera getCarrera() { return carrera; }
    public void setCarrera(Carrera carrera) { this.carrera = carrera; }

    // ---- Patrón State: delegación al estado actual ----
    public EstadoEstudiante getEstado() { return estado; }
    public void setEstado(EstadoEstudiante estado) {
        this.estado = estado != null ? estado : new EstadoActivo();
    }
    public String getNombreEstado() { return estado.getNombre(); }
    public boolean puedeEditarDatos() { return estado.puedeEditarDatos(); }
    public void activar() { estado.activar(this); }
    public void suspender() { estado.suspender(this); }
    public void graduar() { estado.graduar(this); }
    public void retirar() { estado.retirar(this); }

    /** Promedio calculado (solo lectura para el usuario). */
    public double getPromedio() {
        return calcularPromedio(notaP1, notaP2, notaP3);
    }

    /** Promedio con exactamente 2 decimales para mostrar en pantalla/reportes. */
    public String getPromedioFormateado() {
        return String.format(Locale.US, "%.2f", getPromedio());
    }

    /** Resultado calculado (solo lectura para el usuario). */
    public String getResultado() {
        return determinarResultado(getPromedio());
    }

    /** Nombre completo para visualizacion: nombres seguidos de apellidos. */
    public String getNombreCompleto() {
        return (nombres + " " + apellidos).trim();
    }

    /**
     * Compatibilidad con la version anterior de un solo campo "nombre".
     */
    public String getNombre() { return getNombreCompleto(); }
    public void setNombre(String nombre) { this.nombres = nombre; this.apellidos = ""; }

    @Override
    public String toString() {
        return "ID: " + id + " | Apellidos: " + apellidos + " | Nombres: " + nombres
                + " | Email: " + email
                + " | P1: " + notaP1 + " | P2: " + notaP2 + " | P3: " + notaP3
                + " | Promedio: " + getPromedioFormateado()
                + " | Resultado: " + getResultado()
                + " | Estado: " + getNombreEstado()
                + " | Edad: " + edad + " | Carrera: " + carrera;
    }
}
