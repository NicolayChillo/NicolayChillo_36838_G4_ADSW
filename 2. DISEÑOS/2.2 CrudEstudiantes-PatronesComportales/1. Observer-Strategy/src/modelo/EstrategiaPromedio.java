package modelo;

import java.math.BigDecimal;

/**
 * PATRON STRATEGY - Estrategia (Strategy).
 *
 * Define el algoritmo para calcular el promedio de las tres notas.
 * Las implementaciones concretas encapsulan distintas formas de calculo
 * (simple, ponderado, etc.) sin que Estudiante conozca los detalles.
 */
public interface EstrategiaPromedio {
    /**
     * Calcula el promedio a partir de las tres notas.
     *
     * @return promedio redondeado a 2 decimales segun la estrategia.
     */
    BigDecimal calcular(double p1, double p2, double p3);
}
