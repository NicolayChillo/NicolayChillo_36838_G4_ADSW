package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Contexto del patron FLYWEIGHT.
 *
 * Guarda el ESTADO EXTRINSECO (datos propios de cada estudiante) y una
 * REFERENCIA al flyweight Carrera, que es compartido entre estudiantes.
 *
 * PATRON STRATEGY: el calculo del promedio se delega en una
 * EstrategiaPromedio. Por defecto se usa PromedioSimple para conservar
 * el comportamiento original del sistema.
 *
 * Reglas del modelo:
 *  - ID: obligatorio y unico (la unicidad la valida ControlEstudiante).
 *  - apellidos, nombres y email: obligatorios.
 *  - email: formato valido usuario@dominio.
 *  - notaP1, notaP2, notaP3: decimales obligatorios entre 0 y 20.
 *  - promedio: calculado por la EstrategiaPromedio activa con 2 decimales
 *    (PromedioSimple por defecto). El usuario no lo edita.
 *  - resultado: "Aprobado" si promedio >= 14; "No aprobado" en caso contrario.
 */
public class Estudiante {
    public static final double NOTA_MINIMA = 0.0;
    public static final double NOTA_MAXIMA = 20.0;
    public static final double NOTA_APROBACION = 14.0;
    public static final String RESULTADO_APROBADO = "Aprobado";
    public static final String RESULTADO_NO_APROBADO = "No aprobado";

    private static final EstrategiaPromedio PROMEDIO_SIMPLE = new PromedioSimple();

    private String id;
    private String apellidos;
    private String nombres;
    private String email;
    private double notaP1;
    private double notaP2;
    private double notaP3;
    private int edad;
    private Carrera carrera; // referencia compartida (Flyweight)
    private EstrategiaPromedio estrategiaPromedio; // Strategy

    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3,
                      int edad, Carrera carrera) {
        this(id, apellidos, nombres, email, notaP1, notaP2, notaP3,
                edad, carrera, PROMEDIO_SIMPLE);
    }

    /**
     * Constructor que permite inyectar una estrategia de promedio diferente.
     */
    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3,
                      int edad, Carrera carrera, EstrategiaPromedio estrategiaPromedio) {
        this.id = id;
        this.apellidos = apellidos;
        this.nombres = nombres;
        this.email = email;
        this.notaP1 = notaP1;
        this.notaP2 = notaP2;
        this.notaP3 = notaP3;
        this.edad = edad;
        this.carrera = carrera;
        setEstrategiaPromedio(estrategiaPromedio);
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
     * Calcula el promedio con la estrategia simple. Se conserva por
     * compatibilidad con la vista (vista previa) y con codigo anterior.
     */
    public static double calcularPromedio(double notaP1, double notaP2, double notaP3) {
        return PROMEDIO_SIMPLE.calcular(notaP1, notaP2, notaP3).doubleValue();
    }

    /**
     * Determina el resultado academico a partir del promedio.
     */
    public static String determinarResultado(double promedio) {
        return promedio >= NOTA_APROBACION ? RESULTADO_APROBADO : RESULTADO_NO_APROBADO;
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

    /** Promedio calculado con la estrategia activa (solo lectura para el usuario). */
    public double getPromedio() {
        return getPromedioBigDecimal().doubleValue();
    }

    /** Promedio calculado con la estrategia activa, con 2 decimales. */
    public BigDecimal getPromedioBigDecimal() {
        return estrategiaPromedio.calcular(notaP1, notaP2, notaP3)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Promedio con exactamente 2 decimales para mostrar en pantalla/reportes. */
    public String getPromedioFormateado() {
        return getPromedioBigDecimal().toPlainString();
    }

    public EstrategiaPromedio getEstrategiaPromedio() {
        return estrategiaPromedio;
    }

    /**
     * Permite cambiar dinamicamente la estrategia de calculo del promedio.
     * Si se pasa null se restaura PromedioSimple.
     */
    public void setEstrategiaPromedio(EstrategiaPromedio estrategiaPromedio) {
        this.estrategiaPromedio = (estrategiaPromedio != null)
                ? estrategiaPromedio
                : PROMEDIO_SIMPLE;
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
                + " | Edad: " + edad + " | Carrera: " + carrera;
    }
}
