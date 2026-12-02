package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * PATRON STRATEGY - Estrategia concreta: promedio aritmetico simple.
 *
 * Calcula (p1 + p2 + p3) / 3 con 2 decimales y redondeo HALF_UP.
 * Es la estrategia usada por defecto para conservar el comportamiento
 * original del sistema.
 */
public class PromedioSimple implements EstrategiaPromedio {

    @Override
    public BigDecimal calcular(double p1, double p2, double p3) {
        BigDecimal suma = BigDecimal.valueOf(p1)
                .add(BigDecimal.valueOf(p2))
                .add(BigDecimal.valueOf(p3));
        return suma.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
    }
}
