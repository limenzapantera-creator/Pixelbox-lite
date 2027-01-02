package com.pixelboxlite

import org.junit.Assert.assertEquals
import org.junit.Test

class MathEngineTest {
    @Test fun catalogHasUniqueToolIds() {
        org.junit.Assert.assertTrue("El catálogo debe incluir al menos 500 herramientas", catalog.size >= 500)
        assertEquals(catalog.size, catalog.map { it.id }.distinct().size)
    }

    @Test fun specialCategoryContainsRequestedTools() {
        val specialIds = catalog.filter { it.category == "Special" }.map { it.id }
        org.junit.Assert.assertTrue(specialIds.contains("calc"))
        org.junit.Assert.assertTrue(specialIds.contains("audioeditor"))
        org.junit.Assert.assertTrue(specialIds.contains("translator"))
    }

    @Test fun respectsOperatorPrecedence() {
        assertEquals(14.0, ExpressionParser("2 + 3 * 4").parse(), 0.000001)
    }

    @Test fun handlesParenthesesAndPowers() {
        assertEquals(25.0, ExpressionParser("(2 + 3)^2").parse(), 0.000001)
    }

    @Test fun evaluatesExpressionsWithVariables() {
        assertEquals(10.0, ExpressionParser("x^2 + 3*x", mapOf("x" to 2.0)).parse(), 0.000001)
    }

    @Test fun unaryMinusHasCorrectPrecedence() {
        assertEquals(-4.0, ExpressionParser("-2^2").parse(), 0.000001)
        assertEquals(0.25, ExpressionParser("2^-2").parse(), 0.000001)
    }

    @Test fun supportsSquareRootAndPi() {
        assertEquals(2.0, ExpressionParser("sqrt(π^2 - 5.869604401)").parse(), 0.00001)
    }

    @Test fun trigonometryUsesDegrees() {
        assertEquals(1.0, ExpressionParser("sin(90)").parse(), 0.000001)
    }

    @Test fun convertsRomanNumerals() {
        assertEquals("MCMXCIX", toRoman(1999))
        assertEquals(1999, fromRoman("MCMXCIX"))
        assertEquals(null, fromRoman("IIII"))
    }

    @Test fun factorizesCompositeNumbers() {
        assertEquals(listOf(2L, 2L, 2L, 3L, 3L, 5L), primeFactors(360L))
    }

    @Test fun convertsTemperature() {
        assertEquals(32.0, convertUnits(0.0, "Temperatura", "Celsius", "Fahrenheit"), 0.000001)
    }

    @Test fun convertsKilometresToMetres() {
        assertEquals(2500.0, convertUnits(2.5, "Longitud", "Kilómetro", "Metro"), 0.000001)
    }

    @Test fun convertsSpeedAndTime() {
        assertEquals(10.0, convertUnits(36.0, "Velocidad", "Kilómetro/hora", "Metro/segundo"), 0.000001)
        assertEquals(120.0, convertUnits(2.0, "Tiempo", "Minuto", "Segundo"), 0.000001)
    }

    @Test fun supportsScientificFunctions() {
        assertEquals(2.0, ExpressionParser("log(100) + ln(e) - 1").parse(), 0.000001)
        assertEquals(1.0, ExpressionParser("cos(0)").parse(), 0.000001)
    }
}
