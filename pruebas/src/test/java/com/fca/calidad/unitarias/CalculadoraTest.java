package com.fca.calidad.unitarias;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class CalculadoraTest {

    private Calculadora calculadora;

    @BeforeEach
    public void setUp() {
        calculadora = new Calculadora();
    }

    @Test
    @DisplayName("Prueba del método suma")
    public void testSuma() {
        double operador1 = 10.0;
        double operador2 = 5.0;
        double esperado = 15.0;

        double resultado = calculadora.suma(operador1, operador2);

        assertThat(resultado).isEqualTo(esperado);
    }

    @ParameterizedTest(name = "Caso {index}: {0} + {1} = {2}")
    @CsvSource({
        "1.0, 2.0, 3.0",
        "10.0, 5.0, 15.0",
        "100.0, 250.0, 350.0",
        "0.5, 0.5, 1.0"
    })
    @DisplayName("Prueba parametrizada para suma con números positivos")
    public void testSumaPositivos(double operador1, double operador2, double esperado) {
        double resultado = calculadora.suma(operador1, operador2);

        assertThat(resultado).isEqualTo(esperado);
    }

    @Test
    @DisplayName("Prueba del método resta")
    public void testResta() {
        double operador1 = 10.0;
        double operador2 = 4.0;
        double esperado = 6.0;

        double resultado = calculadora.resta(operador1, operador2);

        assertThat(resultado).isEqualTo(esperado);
    }

    @Test
    @DisplayName("Prueba del método multiplica (multiplicación)")
    public void testMultiplica() {
        double operador1 = 5.0;
        double operador2 = 4.0;
        double esperado = 20.0;

        double resultado = calculadora.multiplica(operador1, operador2);

        assertThat(resultado).isEqualTo(esperado);
    }

    @Test
    @DisplayName("Prueba del método divide (división)")
    public void testDivide() {
        double operador1 = 20.0;
        double operador2 = 4.0;
        double esperado = 5.0;

        double resultado = calculadora.divide(operador1, operador2);

        assertThat(resultado).isEqualTo(esperado);
    }
}
