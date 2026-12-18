import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ParserTest {

    private fun parse(expression: String): Expr {
        val tokens = Tokenizer(expression).tokenize()
        return Parser(tokens).parse()
    }

    @Test
    fun `valid expressions`() {
        assertEquals(
            5.0,
            Evaluator().evaluate(parse("2+3"))
        )

        assertEquals(
            14.0,
            Evaluator().evaluate(parse("2+3*4"))
        )

        assertEquals(
            20.0,
            Evaluator().evaluate(parse("(2+3)*4"))
        )

        assertEquals(
            -2.0,
            Evaluator().evaluate(parse("-3+1"))
        )
    }

    @Test
    fun `power is right associative`() {
        assertEquals(
            512.0,
            Evaluator().evaluate(parse("2^3^2"))
        )
    }

    @Test
    fun `invalid expressions`() {
        assertFailsWith<IllegalArgumentException> {
            parse("")
        }

        assertFailsWith<IllegalArgumentException> {
            parse("5+")
        }

        assertFailsWith<IllegalArgumentException> {
            parse("2+3)")
        }

        assertFailsWith<IllegalArgumentException> {
            parse("(2+3")
        }

        assertFailsWith<IllegalArgumentException> {
            parse("2**")
        }
    }

    @Test
    fun `nesting limit`() {
        val expression = "(".repeat(51) + "1" + ")".repeat(51)

        assertFailsWith<IllegalArgumentException> {
            parse(expression)
        }
    }
}