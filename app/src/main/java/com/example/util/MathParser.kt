package com.example.util

import kotlin.math.*

object MathParser {

    fun eval(str: String, xVal: Double = 0.0): Double {
        return object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < str.length) str[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < str.length) throw RuntimeException("Unexpected character: " + ch.toChar())
                return x
            }

            // Grammar:
            // expression = term | expression `+` term | expression `-` term
            // term = factor | term `*` factor | term `/` factor | term `%` factor
            // factor = `+` factor | `-` factor | `(` expression `)` | number | functionName factor | factor `^` factor

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm() // addition
                    else if (eat('-'.code)) x -= parseTerm() // subtraction
                    else return x
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor() // multiplication
                    else if (eat('/'.code)) x /= parseFactor() // division
                    else if (eat('%'.code)) x %= parseFactor() // modulo
                    else return x
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor() // unary plus
                if (eat('-'.code)) return -parseFactor() // unary minus

                var x: Double
                val startPos = pos
                if (eat('('.code)) { // parentheses
                    x = parseExpression()
                    eat(')'.code)
                } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) { // numbers
                    while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                    x = str.substring(startPos, pos).toDouble()
                } else if ((ch >= 'a'.code && ch <= 'z'.code) || ch == 'π'.code || ch == 'e'.code || ch == 'x'.code || ch == 'X'.code) { // variables, constants, functions
                    while ((ch >= 'a'.code && ch <= 'z'.code) || ch == 'π'.code || ch == 'e'.code || ch == 'x'.code || ch == 'X'.code) nextChar()
                    val id = str.substring(startPos, pos)
                    if (id == "x" || id == "X") {
                        x = xVal
                    } else if (id == "pi" || id == "π") {
                        x = PI
                    } else if (id == "e") {
                        x = E
                    } else {
                        // Function arguments starting either with '(' or without
                        val arg = parseFactor()
                        x = when (id) {
                            "sin" -> sin(Math.toRadians(arg)) // default to degrees for calculator friendliness
                            "cos" -> cos(Math.toRadians(arg))
                            "tan" -> tan(Math.toRadians(arg))
                            "sinrad" -> sin(arg)
                            "cosrad" -> cos(arg)
                            "tanrad" -> tan(arg)
                            "asin" -> Math.toDegrees(asin(arg))
                            "acos" -> Math.toDegrees(acos(arg))
                            "atan" -> Math.toDegrees(atan(arg))
                            "asinrad" -> asin(arg)
                            "acosrad" -> acos(arg)
                            "atanrad" -> atan(arg)
                            "log" -> log10(arg)
                            "ln" -> ln(arg)
                            "sqrt" -> sqrt(arg)
                            "abs" -> abs(arg)
                            "exp" -> exp(arg)
                            "fact" -> factorial(arg)
                            else -> throw RuntimeException("Unknown function: $id")
                        }
                    }
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }

                if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation

                // Parse trailing factorial operator '!'
                if (eat('!'.code)) {
                    x = factorial(x)
                }

                return x
            }

            private fun factorial(n: Double): Double {
                val num = n.roundToInt()
                if (num < 0) return 0.0
                if (num > 171) return Double.POSITIVE_INFINITY
                var result = 1.0
                for (i in 1..num) {
                    result *= i
                }
                return result
            }
        }.parse()
    }
}
