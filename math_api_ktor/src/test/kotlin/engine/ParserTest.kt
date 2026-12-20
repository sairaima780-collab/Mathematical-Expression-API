
package com.example.engine.test

import com.example.engine.*
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertEquals

class ParserTest {

    // ==========================================
    // 1. BASIC EXPRESSION VALIDATION
    // ==========================================

    @Test
    fun `should parse a simple addition`() {
        val tokens = Tokenizer("10 + 5").tokenize()

        val ast = Parser(tokens).parse()

        val binary = assertIs<BinaryExpr>(ast)

        assertEquals(Operator.PLUS, binary.operator)
        assertIs<NumberExpr>(binary.left)
        assertIs<NumberExpr>(binary.right)
    }

    @Test
    fun `should parse multiplication`() {
        val tokens = Tokenizer("10 * 5").tokenize()

        val ast = Parser(tokens).parse()

        val binary = assertIs<BinaryExpr>(ast)

        assertEquals(Operator.MULTIPLY, binary.operator)
    }

    @Test
    fun `should parse nested parentheses`() {
        val tokens = Tokenizer("(10 + (5 * 2))").tokenize()

        Parser(tokens).parse()
    }

    // ==========================================
    // 2. PARENTHESES VALIDATION
    // ==========================================

    @Test
    fun `should reject missing closing parenthesis`() {
        val tokens = Tokenizer("(10 + 5").tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    @Test
    fun `should reject unexpected closing parenthesis`() {
        val tokens = Tokenizer("10 + 5)").tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    @Test
    fun `should reject extra closing parenthesis`() {
        val tokens = Tokenizer("(10 + 5))").tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    @Test
    fun `should reject empty parentheses`() {
        val tokens = Tokenizer("()").tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    // ==========================================
    // 3. NESTING DEPTH VALIDATION
    // ==========================================

    @Test
    fun `should accept exactly 50 nested parentheses`() {

        val expression =
            "(".repeat(50) + "1" + ")".repeat(50)

        val tokens = Tokenizer(expression).tokenize()

        Parser(tokens).parse()
    }

    @Test
    fun `should reject more than 50 nested parentheses`() {

        val expression =
            "(".repeat(51) + "1" + ")".repeat(51)

        val tokens = Tokenizer(expression).tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    @Test
    fun `should accept parentheses with less than 50 nesting levels`() {

        val expression =
            "(".repeat(10) + "1" + ")".repeat(10)

        val tokens = Tokenizer(expression).tokenize()

        Parser(tokens).parse()
    }

    // ==========================================
    // 4. MISSING OPERANDS
    // ==========================================

    @Test
    fun `should reject expression ending with operator`() {
        val tokens = Tokenizer("10 +").tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    @Test
    fun `should reject expression starting with multiplication`() {
        val tokens = Tokenizer("* 10").tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    @Test
    fun `should reject consecutive operators`() {
        val tokens = Tokenizer("10 + * 5").tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    // ==========================================
    // 5. INVALID EXPRESSION STRUCTURE
    // ==========================================

    @Test
    fun `should reject consecutive numbers`() {
        val tokens = Tokenizer("10 20").tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    @Test
    fun `should reject empty token list`() {
        assertFailsWith<IllegalArgumentException> {
            Parser(emptyList()).parse()
        }
    }

    @Test
    fun `should reject missing operand inside parentheses`() {
        val tokens = Tokenizer("(10 + )").tokenize()

        assertFailsWith<IllegalArgumentException> {
            Parser(tokens).parse()
        }
    }

    // ==========================================
    // 6. POWER OPERATOR
    // ==========================================

    @Test
    fun `should parse caret power operator`() {
        val tokens = Tokenizer("2 ^ 3").tokenize()

        val ast = Parser(tokens).parse()

        val binary = assertIs<BinaryExpr>(ast)

        assertEquals(Operator.POWER, binary.operator)
    }

    @Test
    fun `should parse double star power operator`() {
        val tokens = Tokenizer("2 ** 3").tokenize()

        val ast = Parser(tokens).parse()

        val binary = assertIs<BinaryExpr>(ast)

        assertEquals(Operator.POWER, binary.operator)
    }

    // ==========================================
    // 7. UNARY OPERATORS
    // ==========================================

    @Test
    fun `should parse negative number`() {
        val tokens = Tokenizer("-10").tokenize()

        val ast = Parser(tokens).parse()

        val unary = assertIs<UnaryExpr>(ast)

        assertEquals(Operator.MINUS, unary.operator)
    }

    @Test
    fun `should parse multiple unary minus operators`() {
        val tokens = Tokenizer("--10").tokenize()

        val ast = Parser(tokens).parse()

        assertIs<UnaryExpr>(ast)
    }
}
