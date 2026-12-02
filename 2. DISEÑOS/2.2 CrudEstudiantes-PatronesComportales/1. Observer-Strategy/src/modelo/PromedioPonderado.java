package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * PATRON STRATEGY - Estrategia concreta: promedio ponderado.
 *
 * Pondera las notas con 30% para P1, 30% para P2 y 40% para P3.
 * El resultado se redondea a 2 decimales con HALF_UP.
 */
public class PromedioPonderado implements EstrategiaPromedio {
    private static final BigDecimal PESO_P1 = new BigDecimal("0.34");
    private static final BigDecimal PESO_P2 = new BigDecimal("0.33");
    private static final BigDecimal PESO_P3 = new BigDecimal("0.33");

    @Override
    public BigDecimal calcular(double p1, double p2, double p3) {
        BigDecimal ponderado = BigDecimal.valueOf(p1).multiply(PESO_P1)
                .add(BigDecimal.valueOf(p2).multiply(PESO_P2))
                .add(BigDecimal.valueOf(p3).multiply(PESO_P3));
        return ponderado.setScale(2, RoundingMode.HALF_UP);
    }
}
