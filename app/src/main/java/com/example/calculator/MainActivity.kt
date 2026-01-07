package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var display: TextView
    private lateinit var history: TextView

    private var currentValue = 0.0
    private var lastOperator = ""
    private var isNewInput = true
    private var expression = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_main)

        display = findViewById(R.id.display)
        history = findViewById(R.id.history)

        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        // Number buttons with auto-comma formatting
        for (id in numberButtons) {
            findViewById<Button>(id).setOnClickListener {
                val btn = it as Button
                val currentText = display.text.toString().replace(",", "")

                val newText = if (isNewInput || currentText == "0") {
                    btn.text.toString()
                } else {
                    currentText + btn.text
                }

                display.text = formatWithCommas(newText)
                isNewInput = false
            }
        }

        // Dot button
        findViewById<Button>(R.id.btnDot).setOnClickListener {
            val currentText = display.text.toString()
            if (isNewInput) {
                display.text = "0."
                isNewInput = false
            } else if (!currentText.contains(".")) {
                display.text = currentText + "."
            }
        }

        // Backspace button
        findViewById<Button>(R.id.btnBackspace).setOnClickListener {
            val currentText = display.text.toString().replace(",", "")
            if (!isNewInput && currentText.isNotEmpty()) {
                val newText = currentText.dropLast(1)
                if (newText.isEmpty()) {
                    display.text = "0"
                    isNewInput = true
                } else {
                    display.text = formatWithCommas(newText)
                }
            }
        }

        // Operators
        findViewById<Button>(R.id.btnAdd).setOnClickListener { applyOperator("+") }
        findViewById<Button>(R.id.btnSub).setOnClickListener { applyOperator("-") }
        findViewById<Button>(R.id.btnMul).setOnClickListener { applyOperator("*") }
        findViewById<Button>(R.id.btnDiv).setOnClickListener { applyOperator("/") }

        // Percentage
        findViewById<Button>(R.id.btnPercent).setOnClickListener { applyPercent() }

        // Equal
        findViewById<Button>(R.id.btnEqual).setOnClickListener {
            calculate()
            lastOperator = ""
            expression = ""
            history.text = ""
            isNewInput = true
        }

        // Clear
        findViewById<Button>(R.id.btnClear).setOnClickListener {
            currentValue = 0.0
            lastOperator = ""
            isNewInput = true
            expression = ""
            display.text = "0"
            history.text = ""
        }
    }

    private fun applyOperator(op: String) {
        val input = display.text.toString().replace(",", "").toDoubleOrNull() ?: 0.0

        if (lastOperator.isEmpty()) {
            currentValue = input
        } else if (!isNewInput) {
            calculate()
        }

        lastOperator = op
        expression = removeZero(currentValue) + " " + op
        history.text = expression
        isNewInput = true
    }

    // Correct percentage logic
    private fun applyPercent() {
        val input = display.text.toString().replace(",", "").toDoubleOrNull() ?: 0.0

        val percentValue = when (lastOperator) {
            "+" -> (currentValue * input) / 100.0
            "-" -> (currentValue * input) / 100.0
            "*" -> input / 100.0
            "/" -> input / 100.0
            else -> input / 100.0
        }

        display.text = removeZero(percentValue)

        if (lastOperator.isNotEmpty()) {
            calculate()
            history.text = ""
            expression = ""
            isNewInput = true
            lastOperator = ""
        }
    }

    private fun calculate() {
        val value = display.text.toString().replace(",", "").toDoubleOrNull() ?: 0.0

        currentValue = when (lastOperator) {
            "+" -> currentValue + value
            "-" -> currentValue - value
            "*" -> currentValue * value
            "/" -> if (value != 0.0) currentValue / value else 0.0
            else -> value
        }

        display.text = removeZero(currentValue)
        isNewInput = true
    }

    private fun removeZero(value: Double): String {
        return if (value % 1 == 0.0) {
            NumberFormat.getNumberInstance(Locale.US).format(value.toLong())
        } else {
            value.toString()
        }
    }

    private fun formatWithCommas(input: String): String {
        return try {
            val value = input.toLong()
            NumberFormat.getNumberInstance(Locale.US).format(value)
        } catch (e: Exception) {
            input
        }
    }
}
