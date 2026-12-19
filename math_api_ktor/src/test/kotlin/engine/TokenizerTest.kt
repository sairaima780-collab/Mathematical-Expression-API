
package com.example.engine.test

import com.example.engine.LeftParen
import com.example.engine.NumberToken
import com.example.engine.Operator
import com.example.engine.OperatorToken
import com.example.engine.RightParen
import com.example.engine.Tokenizer
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TokenizerTest {

    // ==========================================
    // 1. BASIC NUMBER TOKENIZATION
    // ==========================================

    @Test
    fun `should tokenize integer`() {
        val tokens = Tokenizer("123").tokenize()

        assertEquals(
            listOf(NumberToken(BigDecimal("123"))),
            tokens
        )
    }

    @Test
    fun `should tokenize decimal number`() {
        val tokens = Tokenizer("123.45").tokenize()

        assertEquals(
            listOf(NumberToken(BigDecimal("123.45"))),
            tokens
        )
    }

    @Test
    fun `should accept decimal starting with dot`() {
        val tokens = Tokenizer(".5").tokenize()

        assertEquals(
            listOf(NumberToken(BigDecimal("0.5"))),
            tokens
        )
    }

    @Test
    fun `should tokenize zero`() {
        val tokens = Tokenizer("0").tokenize()

        assertEquals(
            listOf(NumberToken(BigDecimal("0"))),
            tokens
        )
    }

    @Test
    fun `should tokenize multiple numbers`() {
        val tokens = Tokenizer("10 + 20").tokenize()

        assertEquals(
            listOf(
                NumberToken(BigDecimal("10")),
                OperatorToken(Operator.PLUS),
                NumberToken(BigDecimal("20"))
            ),
            tokens
        )
    }


    // ==========================================
    // 2. DECIMAL VALIDATION
    // ==========================================

    @Test
    fun `should reject only decimal point`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer(".").tokenize()
        }
    }

    @Test
    fun `should reject number ending with decimal point`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("5.").tokenize()
        }
    }

    @Test
    fun `should reject multiple decimal points`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("12.34.56").tokenize()
        }
    }

    @Test
    fun `should reject multiple decimal points in one number`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("1.2.3").tokenize()
        }
    }

    @Test
    fun `should accept decimal with exactly 10 decimal places`() {
        val tokens = Tokenizer("1.1234567890").tokenize()

        assertEquals(
            listOf(NumberToken(BigDecimal("1.1234567890"))),
            tokens
        )
    }

    @Test
    fun `should reject more than 10 decimal places`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("1.12345678901").tokenize()
        }
    }


    // ==========================================
    // 3. DIGIT LIMIT VALIDATION
    // ==========================================

    @Test
    fun `should accept exactly 15 digits`() {
        val tokens = Tokenizer("123456789012345").tokenize()

        assertEquals(
            listOf(NumberToken(BigDecimal("123456789012345"))),
            tokens
        )
    }

    @Test
    fun `should reject more than 15 digits`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("1234567890123456").tokenize()
        }
    }

    @Test
    fun `should count digits without decimal point`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("123456789012345.1").tokenize()
        }
    }

    @Test
    fun `should allow 15 digits including decimal digits`() {
        val tokens = Tokenizer("12345.1234567890").tokenize()

        assertEquals(1, tokens.size)

        assertEquals(
            NumberToken(BigDecimal("12345.1234567890")),
            tokens.first()
        )
    }


    // ==========================================
    // 4. EXPRESSION LENGTH VALIDATION
    // ==========================================

    @Test
    fun `should accept expression with exactly 250 characters`() {
        val expression = "1" + " ".repeat(249)

        assertEquals(250, expression.length)

        val tokens = Tokenizer(expression).tokenize()

        assertEquals(
            listOf(NumberToken(BigDecimal("1"))),
            tokens
        )
    }

    @Test
    fun `should reject expression exceeding 250 characters`() {
        val expression = "1".repeat(251)

        assertFailsWith<IllegalArgumentException> {
            Tokenizer(expression).tokenize()
        }
    }

    @Test
    fun `should reject empty expression`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("").tokenize()
        }
    }

    @Test
    fun `should reject whitespace only expression`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("     ").tokenize()
        }
    }


    // ==========================================
    // 5. OPERATOR TOKENIZATION
    // ==========================================

    @Test
    fun `should tokenize addition`() {
        assertEquals(
            listOf(
                NumberToken(BigDecimal("2")),
                OperatorToken(Operator.PLUS),
                NumberToken(BigDecimal("3"))
            ),
            Tokenizer("2+3").tokenize()
        )
    }

    @Test
    fun `should tokenize subtraction`() {
        assertEquals(
            listOf(
                NumberToken(BigDecimal("5")),
                OperatorToken(Operator.MINUS),
                NumberToken(BigDecimal("2"))
            ),
            Tokenizer("5-2").tokenize()
        )
    }

    @Test
    fun `should tokenize multiplication`() {
        assertEquals(
            listOf(
                NumberToken(BigDecimal("4")),
                OperatorToken(Operator.MULTIPLY),
                NumberToken(BigDecimal("3"))
            ),
            Tokenizer("4*3").tokenize()
        )
    }

    @Test
    fun `should tokenize division`() {
        assertEquals(
            listOf(
                NumberToken(BigDecimal("8")),
                OperatorToken(Operator.DIVIDE),
                NumberToken(BigDecimal("2"))
            ),
            Tokenizer("8/2").tokenize()
        )
    }

    @Test
    fun `should tokenize modulo`() {
        assertEquals(
            listOf(
                NumberToken(BigDecimal("10")),
                OperatorToken(Operator.MODULO),
                NumberToken(BigDecimal("3"))
            ),
            Tokenizer("10%3").tokenize()
        )
    }

    @Test
    fun `should tokenize caret power`() {
        assertEquals(
            listOf(
                NumberToken(BigDecimal("2")),
                OperatorToken(Operator.POWER),
                NumberToken(BigDecimal("3"))
            ),
            Tokenizer("2^3").tokenize()
        )
    }

    @Test
    fun `should tokenize double star power`() {
        assertEquals(
            listOf(
                NumberToken(BigDecimal("2")),
                OperatorToken(Operator.POWER),
                NumberToken(BigDecimal("3"))
            ),
            Tokenizer("2**3").tokenize()
        )
    }


    // ==========================================
    // 6. OPERATOR COUNT LIMIT
    // ==========================================

    @Test
    fun `should accept exactly 40 operators`() {
        val expression = "1+".repeat(40) + "1"

        val tokens = Tokenizer(expression).tokenize()

        assertEquals(81, tokens.size)
    }

    @Test
    fun `should reject more than 40 operators`() {
        val expression = "1+".repeat(41) + "1"

        assertFailsWith<IllegalArgumentException> {
            Tokenizer(expression).tokenize()
        }
    }

    @Test
    fun `double star should count as one operator`() {
        val expression = "1**".repeat(40) + "1"

        val tokens = Tokenizer(expression).tokenize()

        assertEquals(81, tokens.size)
    }

    @Test
    fun `mixed power operators should count correctly`() {
        val expression = "1**1^1"

        val tokens = Tokenizer(expression).tokenize()

        assertEquals(
            listOf(
                NumberToken(BigDecimal("1")),
                OperatorToken(Operator.POWER),
                NumberToken(BigDecimal("1")),
                OperatorToken(Operator.POWER),
                NumberToken(BigDecimal("1"))
            ),
            tokens
        )
    }


    // ==========================================
    // 7. PARENTHESES
    // ==========================================

    @Test
    fun `should tokenize left and right parentheses`() {
        assertEquals(
            listOf(
                LeftParen,
                NumberToken(BigDecimal("2")),
                OperatorToken(Operator.PLUS),
                NumberToken(BigDecimal("3")),
                RightParen
            ),
            Tokenizer("(2+3)").tokenize()
        )
    }

    @Test
    fun `should tokenize nested parentheses`() {
        val tokens = Tokenizer("((2+3)*4)").tokenize()

        assertEquals(9, tokens.size)
    }


    // ==========================================
    // 8. WHITESPACE
    // ==========================================

    @Test
    fun `should ignore spaces`() {
        assertEquals(
            Tokenizer("2+3").tokenize(),
            Tokenizer("2 + 3").tokenize()
        )
    }

    @Test
    fun `should ignore tabs and newlines`() {
        assertEquals(
            Tokenizer("2+3").tokenize(),
            Tokenizer("2\t+\n3").tokenize()
        )
    }


    // ==========================================
    // 9. INVALID CHARACTERS
    // ==========================================

    @Test
    fun `should reject alphabetic characters`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("2+a").tokenize()
        }
    }

    @Test
    fun `should reject unsupported symbols`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("2&3").tokenize()
        }
    }

    @Test
    fun `should reject comma`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("2,3").tokenize()
        }
    }

    @Test
    fun `should reject unsupported characters`() {
        assertFailsWith<IllegalArgumentException> {
            Tokenizer("2@3").tokenize()
        }
    }
}
