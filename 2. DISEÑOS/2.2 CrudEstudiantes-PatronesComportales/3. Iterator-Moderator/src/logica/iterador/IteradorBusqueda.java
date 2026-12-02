package logica.iterador;

import modelo.Estudiante;

import java.util.List;
import java.util.Locale;

/**
 * PATRON ITERATOR - Iterador concreto: busqueda de texto.
 *
 * Recorre solo los estudiantes cuyo ID, nombres, apellidos, email, resultado
 * academico, promedio, edad o carrera contienen el texto indicado (sin
 * distinguir mayusculas/minusculas).
 *
 * De esta forma, escribir "Aprobado", "SOF" o "17.00" tambien funciona como
 * busqueda, ademas de buscar por nombre o apellido.
 */
public class IteradorBusqueda extends IteradorListaEstudiantes {

    public IteradorBusqueda(List<Estudiante> elementos, String texto) {
        super(elementos, e -> coincide(e, texto));
    }

    private static boolean coincide(Estudiante e, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase(Locale.ROOT);
        return contiene(e.getId(), buscado)
                || contiene(e.getNombres(), buscado)
                || contiene(e.getApellidos(), buscado)
                || contiene(e.getEmail(), buscado)
                || coincideResultado(e.getResultado(), buscado)
                || contiene(e.getPromedioFormateado(), buscado)
                || contiene(String.valueOf(e.getEdad()), buscado)
                || contiene(e.getCarrera().getCodigo(), buscado)
                || contiene(e.getCarrera().getNombre(), buscado)
                || contiene(e.getCarrera().getFacultad(), buscado);
    }

    /**
     * El resultado se compara por prefijo para evitar que "Aprobado"
     * coincida con "No aprobado" (que contiene esa subcadena).
     */
    private static boolean coincideResultado(String resultado, String buscado) {
        return resultado != null
                && resultado.toLowerCase(Locale.ROOT).startsWith(buscado);
    }

    private static boolean contiene(String valor, String buscado) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(buscado);
    }
}
