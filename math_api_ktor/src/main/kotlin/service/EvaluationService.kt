package com.example.service

import com.example.engine.Tokenizer
import com.example.engine.Parser
import com.example.engine.Evaluator

class EvaluationService {

    fun evaluate(expression: String): Double {

        // Step 1: Convert the expression into tokens
        val tokens = Tokenizer(expression).tokenize()

        // Step 2: Convert tokens into an Abstract Syntax Tree
        val ast = Parser(tokens).parse()

        // Step 3: Evaluate the AST and obtain the result
        return Evaluator().evaluate(ast)
    }
}
