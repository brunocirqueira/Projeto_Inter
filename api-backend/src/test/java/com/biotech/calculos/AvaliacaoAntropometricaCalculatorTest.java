package com.biotech.calculos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testes unitários do calculador — validam fórmulas sem subir o Spring nem o banco.
 */
class AvaliacaoAntropometricaCalculatorTest {

    @Test
    void homem75kg175cm25anos() {
        var r = AvaliacaoAntropometricaCalculator.calcular(75, 175, 25, "M");

        assertEquals(24.49, r.imc(), 0.1);
        assertEquals(18.94, r.gorduraPct(), 0.1);
        assertEquals(14.20, r.gorduraKg(), 0.1);
        assertEquals(60.80, r.massaMagraKg(), 0.1);
        assertEquals(44.51, r.aguaL(), 0.1);
        assertEquals(59.35, r.aguaPct(), 0.1);
        assertEquals(1723.75, r.tmb(), 0.1);
    }

    @Test
    void mulher60kg165cm30anos() {
        var r = AvaliacaoAntropometricaCalculator.calcular(60, 165, 30, "F");

        assertEquals(1320.25, r.tmb(), 0.1);
        assertEquals(0, AvaliacaoAntropometricaCalculator.codigoSexoDeurenberg("F"));
        assertEquals(1, AvaliacaoAntropometricaCalculator.codigoSexoDeurenberg("M"));
    }
}
