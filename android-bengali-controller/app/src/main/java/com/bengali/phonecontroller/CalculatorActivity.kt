package com.bengali.phonecontroller

import android.os.Bundle
import android.widget.*

class CalculatorActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var tvDisplay: TextView
    private lateinit var tvExpression: TextView

    private var currentInput = ""
    private var expression = ""
    private var justEvaluated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        tvDisplay = findViewById(R.id.tvResult)
        tvExpression = findViewById(R.id.tvExpression)

        setupMicButton(micBtn, statusText)
        setupButtons()
        tts.speak("${getString(R.string.calculator_title)}। সংখ্যা চাপুন।")
    }

    private fun setupButtons() {
        val numIds = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        numIds.forEachIndexed { index, id ->
            findViewById<Button>(id)?.setOnClickListener { appendChar(index.toString()) }
        }

        findViewById<Button>(R.id.btnDot)?.setOnClickListener { appendChar(".") }
        findViewById<Button>(R.id.btnPlus)?.setOnClickListener { appendOp("+") }
        findViewById<Button>(R.id.btnMinus)?.setOnClickListener { appendOp("-") }
        findViewById<Button>(R.id.btnMultiply)?.setOnClickListener { appendOp("×") }
        findViewById<Button>(R.id.btnDivide)?.setOnClickListener { appendOp("÷") }
        findViewById<Button>(R.id.btnPercent)?.setOnClickListener { appendOp("%") }
        findViewById<Button>(R.id.btnEquals)?.setOnClickListener { evaluate() }
        findViewById<Button>(R.id.btnClear)?.setOnClickListener { clear() }
        findViewById<Button>(R.id.btnBack)?.setOnClickListener { backspace() }
    }

    private fun appendChar(c: String) {
        if (justEvaluated) { currentInput = ""; expression = ""; justEvaluated = false }
        currentInput += c
        updateDisplay()
    }

    private fun appendOp(op: String) {
        if (currentInput.isNotEmpty()) {
            expression += currentInput + op
            currentInput = ""
            justEvaluated = false
        }
        tvExpression.text = expression
        tvDisplay.text = ""
    }

    private fun evaluate() {
        val full = expression + currentInput
        if (full.isBlank()) return
        try {
            val result = evalExpression(full)
            tvExpression.text = "$full ="
            val displayResult = if (result == result.toLong().toDouble())
                result.toLong().toString() else result.toString()
            tvDisplay.text = displayResult
            tts.speak("ফলাফল $displayResult")
            currentInput = displayResult
            expression = ""
            justEvaluated = true
        } catch (e: Exception) {
            tvDisplay.text = "ত্রুটি"
            tts.speak(getString(R.string.calc_error))
        }
    }

    private fun evalExpression(expr: String): Double {
        val normalized = expr.replace("×", "*").replace("÷", "/")
        // Simple two-operand parser
        val ops = listOf("+", "-", "*", "/", "%")
        for (op in ops) {
            val idx = normalized.lastIndexOf(op)
            if (idx > 0) {
                val left = evalExpression(normalized.substring(0, idx))
                val right = normalized.substring(idx + 1).toDouble()
                return when (op) {
                    "+" -> left + right
                    "-" -> left - right
                    "*" -> left * right
                    "/" -> if (right != 0.0) left / right else throw ArithmeticException("÷০")
                    "%" -> left % right
                    else -> throw IllegalArgumentException()
                }
            }
        }
        return normalized.toDouble()
    }

    private fun clear() {
        currentInput = ""; expression = ""; justEvaluated = false
        tvDisplay.text = "০"
        tvExpression.text = ""
    }

    private fun backspace() {
        if (currentInput.isNotEmpty()) {
            currentInput = currentInput.dropLast(1)
            updateDisplay()
        }
    }

    private fun updateDisplay() {
        tvDisplay.text = currentInput.ifEmpty { "০" }
        tvExpression.text = expression
    }

    override fun onVoiceResult(spokenText: String) {
        handleGlobalCommand(VoiceCommandProcessor.parse(spokenText), spokenText)
    }
}
