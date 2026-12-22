package com.kalkulator.nxapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15 and later draw the app under the status and navigation bars. This picks bar
        // icons that stay readable, and safeDrawingPadding keeps the content clear of the bars.
        enableEdgeToEdge()
        setContent {
            Box(Modifier.safeDrawingPadding()) { CalculatorScreen() }
        }
    }
}

private val KEY_ROWS = listOf(
    listOf("C", "(", ")", "⌫"),
    listOf("√", "^", "π", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("%", "0", ".", "=")
)

/** One evaluated calculation kept in the history strip. */
private data class HistoryEntry(val expression: String, val result: String)

private const val MAX_HISTORY = 20

/** Extra keys shown when scientific mode is on. */
private val SCIENTIFIC_KEYS = listOf("sin", "cos", "tan", "log", "ln")

@Composable
fun CalculatorScreen() {
    var expression by remember { mutableStateOf("") }
    var history by remember { mutableStateOf(listOf<HistoryEntry>()) }
    // True right after '=': a digit starts a new calculation, an operator continues from the result.
    var justEvaluated by remember { mutableStateOf(false) }
    var scientific by remember { mutableStateOf(false) }

    fun onKey(key: String) {
        when (key) {
            "C" -> {
                expression = ""
                justEvaluated = false
            }
            "⌫" -> {
                expression = expression.dropLast(1)
                justEvaluated = false
            }
            "=" -> {
                val result = CalculatorEngine.formatResult(expression) ?: return
                if (result != expression) {
                    history = (listOf(HistoryEntry(expression, result)) + history).take(MAX_HISTORY)
                }
                expression = result
                justEvaluated = true
            }
            "sin", "cos", "tan", "log", "ln" -> {
                // Wrapped in parentheses so the argument is unambiguous: sin(30), not sin30+5.
                expression += "$key("
                justEvaluated = false
            }
            else -> {
                val insert = when (key) {
                    "×" -> "*"
                    "÷" -> "/"
                    "−" -> "-"
                    else -> key
                }
                val startsNewValue = justEvaluated &&
                    (insert[0].isDigit() || insert == "." || insert == "(" || insert == "π" || insert == "√")
                if (startsNewValue) expression = ""
                expression += insert
                justEvaluated = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Display(expression, Modifier.weight(1f))
        if (history.isNotEmpty()) {
            HistoryStrip(history, onPick = { expression = it.result })
        }
        FilledTonalButton(
            onClick = { scientific = !scientific },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (scientific) "Sains ▾" else "Sains ▸", fontSize = 16.sp)
        }
        if (scientific) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SCIENTIFIC_KEYS.forEach { key ->
                    FilledTonalButton(
                        onClick = { onKey(key) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(key, fontSize = 16.sp)
                    }
                }
            }
        }
        KEY_ROWS.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    Button(
                        onClick = { onKey(key) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.3f)
                    ) {
                        Text(key, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun Display(expression: String, modifier: Modifier = Modifier) {
    val preview = remember(expression) { CalculatorEngine.formatResult(expression) }
    val shown = expression.ifEmpty { "0" }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = shown,
            fontSize = expressionSize(shown.length),
            textAlign = TextAlign.End,
            maxLines = 3
        )
        Text(
            text = if (preview != null && preview != expression) "= " + preview else " ",
            fontSize = 36.sp,
            textAlign = TextAlign.End,
            maxLines = 1
        )
    }
}

/** Shrinks the display font as the expression grows so it always fits on screen. */
private fun expressionSize(length: Int) = when {
    length <= 6 -> 96.sp
    length <= 10 -> 76.sp
    length <= 14 -> 60.sp
    length <= 20 -> 46.sp
    length <= 28 -> 36.sp
    else -> 28.sp
}

@Composable
private fun HistoryStrip(history: List<HistoryEntry>, onPick: (HistoryEntry) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(history) { entry ->
            FilledTonalButton(onClick = { onPick(entry) }) {
                Text(entry.result, fontSize = 14.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    CalculatorScreen()
}
