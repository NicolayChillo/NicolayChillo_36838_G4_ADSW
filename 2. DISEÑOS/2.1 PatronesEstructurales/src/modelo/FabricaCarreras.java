package modelo;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * PATRON FLYWEIGHT - Fabrica de Flyweights (FlyweightFactory).
 *
 * Administra un pool de objetos Carrera. Si la carrera solicitada ya fue
 * creada, devuelve la MISMA instancia; si no, la crea una sola vez y la
 * guarda en el pool para reutilizarla.
 */
public final class FabricaCarreras {
    // Catalogo de datos intrinsecos disponibles: codigo -> {nombre, facultad, modalidad}
    private static final Map<String, String[]> CATALOGO = new LinkedHashMap<>();
    static {
        CATALOGO.put("SOF", new String[]{"Ingeniería de Software", "DCCO", "Presencial"});
        CATALOGO.put("TI",  new String[]{"Tecnologías de la Información", "DCCO", "En línea"});
        CATALOGO.put("MEC", new String[]{"Mecatrónica", "DECEM", "Presencial"});
        CATALOGO.put("ELE", new String[]{"Electrónica y Automatización", "DEEE", "Presencial"});
    }

    // Pool de flyweights ya creados
    private static final Map<String, Carrera> POOL = new HashMap<>();
    private static int solicitudes = 0;

    private FabricaCarreras() { }

    public static Carrera obtenerCarrera(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de carrera es obligatorio.");
        }
        String clave = codigo.trim().toUpperCase();
        String[] datos = CATALOGO.get(clave);
        if (datos == null) {
            throw new IllegalArgumentException("Carrera no válida. Use: " + CATALOGO.keySet());
        }
        solicitudes++;
        // computeIfAbsent: crea la instancia SOLO si todavia no existe en el pool
        return POOL.computeIfAbsent(clave, k -> new Carrera(k, datos[0], datos[1], datos[2]));
    }

    public static int getInstanciasCreadas() { return POOL.size(); }
    public static int getSolicitudes() { return solicitudes; }
    public static Map<String, Carrera> getPool() { return Collections.unmodifiableMap(POOL); }
    public static String getCodigosDisponibles() { return CATALOGO.keySet().toString(); }
}
