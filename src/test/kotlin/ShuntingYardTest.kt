import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ShuntingYardTest {

    private fun calculate(expression: String): Double {
        val tokens = Tokenizer(expression).tokenize()
        return ShuntingYard().evaluate(tokens)
    }

    @Test
    fun `basic arithmetic`() {
        assertEquals(10.0, calculate("5+5"))
        assertEquals(14.0, calculate("2+3*4"))
        assertEquals(20.0, calculate("(2+3)*4"))
    }

    @Test
    fun `division and modulo`() {
        assertEquals(2.5, calculate("10/4"))
        assertEquals(1.0, calculate("5%2"))
    }

    @Test
    fun `power`() {
        assertEquals(1024.0, calculate("2^10"))
        assertEquals(1024.0, calculate("2**10"))
        assertEquals(512.0, calculate("2^3^2"))
    }

    @Test
    fun `unary minus`() {
        assertEquals(-2.0, calculate("-3+1"))
    }

    @Test
    fun `floating point`() {
        assertEquals(0.3, calculate("0.1+0.2"))
    }

    @Test
    fun `division by zero`() {
        assertFailsWith<ArithmeticException> {
            calculate("5/0")
        }
    }
}