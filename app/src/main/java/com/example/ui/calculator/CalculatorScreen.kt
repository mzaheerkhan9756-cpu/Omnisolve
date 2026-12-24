package com.example.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CalcClearKey
import com.example.ui.theme.CalcEqualsKey
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalOmniColors
import com.example.ui.theme.PlusJakartaSans

data class CalcHistoryEntry(
    val expression: String,
    val result: String,
    val isDegree: Boolean
)

@Composable
fun CalculatorScreen(
    modifier: Modifier = Modifier
) {
    val colors = LocalOmniColors.current
    val haptic = LocalHapticFeedback.current

    var expression by remember { mutableStateOf("") }
    var lastResult by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isDegreeMode by remember { mutableStateOf(true) }
    var showHistory by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<CalcHistoryEntry>() }

    val livePreview = remember(expression, isDegreeMode) {
        if (expression.isBlank()) ""
        else ScientificEngine.evaluate(expression, isDegreeMode)
            .getOrNull()
            ?.let { ScientificEngine.formatResult(it) }
            .orEmpty()
    }

    fun appendToken(token: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorMsg = null
        expression += token
    }

    fun backspace() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorMsg = null
        if (expression.isEmpty()) return
        val multiTokens = listOf("sin(", "cos(", "tan(", "log(", "ln(", "√(")
        val matched = multiTokens.firstOrNull { expression.endsWith(it) }
        expression = if (matched != null) {
            expression.dropLast(matched.length)
        } else {
            expression.dropLast(1)
        }
    }

    fun clearAll() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        expression = ""
        lastResult = ""
        errorMsg = null
    }

    fun evaluateNow() {
        if (expression.isBlank()) return
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        ScientificEngine.evaluate(expression, isDegreeMode).fold(
            onSuccess = { value ->
                val formatted = ScientificEngine.formatResult(value)
                history.add(0, CalcHistoryEntry(expression, formatted, isDegreeMode))
                lastResult = formatted
                expression = formatted
                errorMsg = null
            },
            onFailure = { err ->
                errorMsg = err.message ?: "Error"
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.appBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Controls: Title, Deg/Rad toggle, History toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Scientific Calculator",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colors.heroTitle
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Deg / Rad Toggle Pill
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("calc_deg_rad_toggle")
                            .clickable { isDegreeMode = !isDegreeMode },
                        shape = RoundedCornerShape(50),
                        color = if (isDegreeMode) CalcEqualsKey else colors.panelSurface,
                        border = BorderStroke(1.dp, if (isDegreeMode) CalcEqualsKey else colors.panelBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isDegreeMode) "DEG" else "RAD",
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isDegreeMode) Color.White else colors.heroTitle
                            )
                        }
                    }

                    // History Toggle
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("calc_history_toggle")
                            .clickable { showHistory = !showHistory },
                        shape = RoundedCornerShape(50),
                        color = if (showHistory) Color(0xFF0C6F7D) else colors.panelSurface,
                        border = BorderStroke(1.dp, if (showHistory) Color(0xFF0C6F7D) else colors.panelBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = "Toggle history",
                                tint = if (showHistory) Color.White else colors.heroTitle,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = history.size.toString(),
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (showHistory) Color.White else colors.heroTitle
                            )
                        }
                    }
                }
            }

            // Display Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                shape = RoundedCornerShape(20.dp),
                color = colors.calcDisplayBg,
                border = BorderStroke(1.dp, colors.panelBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (lastResult.isNotEmpty() && lastResult != expression) "= $lastResult"
                        else if (isDegreeMode) "Degrees" else "Radians",
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        color = colors.calcDisplaySub
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = expression.ifEmpty { "0" },
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = colors.calcDisplayInk,
                            maxLines = 1,
                            modifier = Modifier.testTag("calc_expression_display")
                        )
                    }
                    Text(
                        text = errorMsg ?: livePreview.ifEmpty { " " },
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp,
                        color = if (errorMsg != null) CalcClearKey else Color(0xFF38BDF8),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("calc_preview_display")
                    )
                }
            }

            // Optional expandable History Log
            AnimatedVisibility(visible = showHistory) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardSurface,
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Calculation History",
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = colors.cardTitle
                            )
                            if (history.isNotEmpty()) {
                                IconButton(
                                    onClick = { history.clear() },
                                    modifier = Modifier.testTag("calc_clear_history")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Clear calculation history",
                                        tint = colors.cardSubtitle,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = colors.cardDivider)
                        if (history.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No calculations yet.",
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 12.5.sp,
                                    color = colors.cardSubtitle
                                )
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(history) { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                expression = item.result
                                                showHistory = false
                                            }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${item.expression} (${if (item.isDegree) "DEG" else "RAD"})",
                                            fontFamily = JetBrainsMono,
                                            fontSize = 12.sp,
                                            color = colors.cardSubtitle,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "= ${item.result}",
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = colors.cardTitle
                                        )
                                    }
                                    HorizontalDivider(color = colors.cardDivider)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Keypad Rows
            val keySpacing = 8.dp
            Column(verticalArrangement = Arrangement.spacedBy(keySpacing)) {
                // Scientific row 1
                Row(horizontalArrangement = Arrangement.spacedBy(keySpacing)) {
                    CalcKey("sin", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("sin(") }
                    CalcKey("cos", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("cos(") }
                    CalcKey("tan", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("tan(") }
                    CalcKey("log", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("log(") }
                    CalcKey("ln", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("ln(") }
                }
                // Scientific row 2
                Row(horizontalArrangement = Arrangement.spacedBy(keySpacing)) {
                    CalcKey("x²", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("²") }
                    CalcKey("xʸ", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("^") }
                    CalcKey("√", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("√(") }
                    CalcKey("π", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("π") }
                    CalcKey("e", colors.calcFnKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("e") }
                }
                // Control row
                Row(horizontalArrangement = Arrangement.spacedBy(keySpacing)) {
                    CalcKey("C", CalcClearKey, Color.White, Modifier.weight(1f).testTag("calc_key_clear")) { clearAll() }
                    CalcKey("(", colors.calcOpKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("(") }
                    CalcKey(")", colors.calcOpKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken(")") }
                    CalcKey("÷", colors.calcOpKey, Color(0xFF38BDF8), Modifier.weight(1f), fontSize = 22) { appendToken("÷") }
                }
                // 7 8 9 ×
                Row(horizontalArrangement = Arrangement.spacedBy(keySpacing)) {
                    CalcKey("7", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f).testTag("calc_key_7")) { appendToken("7") }
                    CalcKey("8", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f).testTag("calc_key_8")) { appendToken("8") }
                    CalcKey("9", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f).testTag("calc_key_9")) { appendToken("9") }
                    CalcKey("×", colors.calcOpKey, Color(0xFF38BDF8), Modifier.weight(1f), fontSize = 22) { appendToken("×") }
                }
                // 4 5 6 −
                Row(horizontalArrangement = Arrangement.spacedBy(keySpacing)) {
                    CalcKey("4", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("4") }
                    CalcKey("5", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("5") }
                    CalcKey("6", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("6") }
                    CalcKey("−", colors.calcOpKey, Color(0xFF38BDF8), Modifier.weight(1f), fontSize = 22) { appendToken("−") }
                }
                // 1 2 3 +
                Row(horizontalArrangement = Arrangement.spacedBy(keySpacing)) {
                    CalcKey("1", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f).testTag("calc_key_1")) { appendToken("1") }
                    CalcKey("2", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f).testTag("calc_key_2")) { appendToken("2") }
                    CalcKey("3", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f).testTag("calc_key_3")) { appendToken("3") }
                    CalcKey("+", colors.calcOpKey, Color(0xFF38BDF8), Modifier.weight(1f).testTag("calc_key_plus"), fontSize = 22) { appendToken("+") }
                }
                // 0 . ⌫ =
                Row(horizontalArrangement = Arrangement.spacedBy(keySpacing)) {
                    CalcKey("0", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken("0") }
                    CalcKey(".", colors.calcNumKey, colors.calcKeyInk, Modifier.weight(1f)) { appendToken(".") }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.calcOpKey)
                            .clickable(onClick = { backspace() }),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "Backspace",
                            tint = colors.calcKeyInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    CalcKey("=", CalcEqualsKey, Color.White, Modifier.weight(1f).testTag("calc_key_equals"), fontSize = 24) { evaluateNow() }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    fontSize: Int = 16,
    onClick: () -> Unit
) {
    val isSci = label.length >= 2 || label in listOf("√", "π", "e")
    val height = if (isSci) 48.dp else 54.dp
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = if (isSci) PlusJakartaSans else JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize.sp,
            color = contentColor
        )
    }
}
