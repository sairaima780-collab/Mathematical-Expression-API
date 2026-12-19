
package com.example.engine.test

import com.example.engine.*
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class EvaluatorTest {

    private fun calculate(expression: String): BigDecimal {
        val tokens = Tokenizer(expression).tokenize()
        val ast = Parser(tokens).parse()
        return Evaluator().evaluate(ast)
    }

    // Basic arithmetic

    @Test
    fun `should add decimal numbers accurately`() {
        assertEquals(
            BigDecimal("0.3"),
            calculate("0.1 + 0.2")
        )
    }

    @Test
    fun `should subtract numbers`() {
        assertEquals(BigDecimal("7"), calculate("10 - 3"))
    }

    @Test
    fun `should multiply numbers`() {
        assertEquals(
            0,
            BigDecimal("20").compareTo(calculate("4 * 5"))
        )
    }
    @Test
    fun `should handle unary minus`() {
        assertEquals(BigDecimal("-5"), calculate("-5"))
    }

    // Division and modulo

    @Test
    fun `should divide with nine decimal places`() {
        assertEquals(
            BigDecimal("0.333333333"),
            calculate("1 / 3")
        )
    }

    @Test
    fun `should reject division by zero`() {
        assertFailsWith<ArithmeticException> {
            calculate("10 / 0")
        }
    }

    @Test
    fun `should calculate modulo`() {
        assertEquals(BigDecimal("1"), calculate("10 % 3"))
    }

    @Test
    fun `should reject modulo by zero`() {
        assertFailsWith<ArithmeticException> {
            calculate("10 % 0")
        }
    }

    // Power operations

    @Test
    fun `should calculate positive integer power`() {
        assertEquals(BigDecimal("8"), calculate("2^3"))
    }

    @Test
    fun `should calculate negative integer power`() {
        assertEquals(BigDecimal("0.125"), calculate("2^-3"))
    }

    @Test
    fun `should calculate even power of negative base`() {
        assertEquals(BigDecimal("4"), calculate("(-2)^2"))
    }

    @Test
    fun `should calculate odd power of negative base`() {
        assertEquals(BigDecimal("-8"), calculate("(-2)^3"))
    }

    @Test
    fun `should reject fractional exponent`() {
        assertFailsWith<ArithmeticException> {
            calculate("2^0.5")
        }
    }

    @Test
    fun `should reject fractional exponent with negative base`() {
        assertFailsWith<ArithmeticException> {
            calculate("(-2)^0.5")
        }
    }

    @Test
    fun `should reject negative fractional exponent with negative base`() {
        assertFailsWith<ArithmeticException> {
            calculate("-2^0.5")
        }
    }

    @Test
    fun `should reject zero with negative exponent`() {
        assertFailsWith<ArithmeticException> {
            calculate("0^-2")
        }
    }

    // Safety limits

    @Test
    fun `should reject exponent above configured limit`() {
        assertFailsWith<ArithmeticException> {
            calculate("2^101")
        }
    }

    @Test
    fun `should reject excessively large power result`() {
        assertFailsWith<ArithmeticException> {
            calculate("999999999999999^100")
        }
    }

    @Test
    fun `should accept power at configured exponent limit`() {
        assertEquals(
            BigDecimal("1267650600228229401496703205376"),
            calculate("2^100")
        )
    }
}
