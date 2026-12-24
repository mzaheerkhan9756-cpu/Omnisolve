package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FormulaBgTint
import com.example.ui.theme.FormulaBorderTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PlusJakartaSans

/**
 * Pure Jetpack Compose academic math and chemistry (mhchem) renderer.
 * Supports display blocks ($$...$$), inline math ($...$), stacked fractions (\frac{a}{b}),
 * overbarred radicals (\sqrt{x}), superscripts/subscripts, \ce{...} chemical equations,
 * bold markdown (**...**), and Greek/calculus symbols offline with zero WebView overhead.
 */
@Composable
fun MathRichText(
    source: String,
    modifier: Modifier = Modifier,
    color: Color = InkPrimary,
    fontSize: TextUnit = 14.5.sp,
    displayBoxed: Boolean = false
) {
    val segments = remember(source) { splitTopLevelSegments(source) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        segments.forEach { segment ->
            when (segment) {
                is TopSegment.DisplayMath -> {
                    val containerModifier = if (displayBoxed) {
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(FormulaBgTint)
                            .border(1.dp, FormulaBorderTint, RoundedCornerShape(12.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp)
                    }
                    Box(
                        modifier = containerModifier,
                        contentAlignment = Alignment.Center
                    ) {
                        MathFormulaRow(
                            latex = segment.latex,
                            color = color,
                            fontSize = fontSize * 1.08f
                        )
                    }
                }
                is TopSegment.ProseParagraph -> {
                    InlineProseWithMath(
                        text = segment.text,
                        color = color,
                        fontSize = fontSize
                    )
                }
            }
        }
    }
}

private sealed interface TopSegment {
    data class DisplayMath(val latex: String) : TopSegment
    data class ProseParagraph(val text: String) : TopSegment
}

private sealed interface InlineChunk {
    data class Plain(val text: String) : InlineChunk
    data class InlineMath(val latex: String) : InlineChunk
}

private sealed interface MathNode {
    data class TextRun(
        val text: String,
        val isBold: Boolean = false,
        val isItalic: Boolean = false,
        val isSub: Boolean = false,
        val isSup: Boolean = false
    ) : MathNode
    data class Fraction(val num: List<MathNode>, val den: List<MathNode>) : MathNode
    data class Sqrt(val radicand: List<MathNode>, val index: List<MathNode>? = null) : MathNode
    data class Boxed(val inner: List<MathNode>) : MathNode
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineProseWithMath(
    text: String,
    color: Color,
    fontSize: TextUnit
) {
    val chunks = remember(text) { splitInlineMath(text) }
    val hasComplexInlineMath = remember(chunks) {
        chunks.any {
            it is InlineChunk.InlineMath && (it.latex.contains("\\frac") ||
                it.latex.contains("\\dfrac") ||
                it.latex.contains("\\tfrac") ||
                it.latex.contains("\\sqrt") ||
                it.latex.contains("\\boxed"))
        }
    }

    if (!hasComplexInlineMath) {
        val annotated = remember(chunks, color, fontSize) {
            buildAnnotatedString {
                chunks.forEach { chunk ->
                    when (chunk) {
                        is InlineChunk.Plain -> appendMarkdownBold(chunk.text)
                        is InlineChunk.InlineMath -> {
                            appendMathToAnnotated(parseMathNodes(chunk.latex), fontSize)
                        }
                    }
                }
            }
        }
        Text(
            text = annotated,
            color = color,
            fontFamily = PlusJakartaSans,
            fontSize = fontSize,
            lineHeight = fontSize * 1.48f
        )
    } else {
        // Render word/formula flow so stacked fractions and radicals sit neatly inline
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalArrangement = Arrangement.Center
        ) {
            chunks.forEach { chunk ->
                when (chunk) {
                    is InlineChunk.Plain -> {
                        val words = chunk.text.split(Regex("(?<=\\s)|(?=\\s)")).filter { it.isNotEmpty() && it != " " }
                        words.forEach { word ->
                            Text(
                                text = buildAnnotatedString { appendMarkdownBold(word.trim()) },
                                color = color,
                                fontFamily = PlusJakartaSans,
                                fontSize = fontSize,
                                lineHeight = fontSize * 1.45f
                            )
                        }
                    }
                    is InlineChunk.InlineMath -> {
                        MathFormulaRow(
                            latex = chunk.latex,
                            color = color,
                            fontSize = fontSize * 0.98f
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MathFormulaRow(
    latex: String,
    color: Color,
    fontSize: TextUnit
) {
    val nodes = remember(latex) { parseMathNodes(latex) }
    MathNodeListRow(nodes = nodes, color = color, fontSize = fontSize)
}

private sealed interface GroupedNode {
    data class Runs(val runs: List<MathNode.TextRun>) : GroupedNode
    data class Single(val node: MathNode) : GroupedNode
}

private fun groupMathNodes(nodes: List<MathNode>): List<GroupedNode> {
    val grouped = mutableListOf<GroupedNode>()
    val buffer = mutableListOf<MathNode.TextRun>()
    for (node in nodes) {
        if (node is MathNode.TextRun) {
            buffer.add(node)
        } else {
            if (buffer.isNotEmpty()) {
                grouped.add(GroupedNode.Runs(buffer.toList()))
                buffer.clear()
            }
            grouped.add(GroupedNode.Single(node))
        }
    }
    if (buffer.isNotEmpty()) {
        grouped.add(GroupedNode.Runs(buffer.toList()))
    }
    return grouped
}

@Composable
private fun MathNodeListRow(
    nodes: List<MathNode>,
    color: Color,
    fontSize: TextUnit
) {
    val grouped = remember(nodes) { groupMathNodes(nodes) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        grouped.forEach { item ->
            when (item) {
                is GroupedNode.Runs -> {
                    val annotated = remember(item.runs, fontSize) {
                        buildAnnotatedString {
                            item.runs.forEach { run -> appendTextRun(run, fontSize) }
                        }
                    }
                    Text(
                        text = annotated,
                        color = color,
                        fontFamily = PlusJakartaSans,
                        fontSize = fontSize,
                        lineHeight = fontSize * 1.25f
                    )
                }
                is GroupedNode.Single -> when (val node = item.node) {
                    is MathNode.Fraction -> {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .width(IntrinsicSize.Max),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                MathNodeListRow(node.num, color, fontSize * 0.86f)
                            }
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth(),
                                thickness = 1.4.dp,
                                color = color
                            )
                            Box(
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                MathNodeListRow(node.den, color, fontSize * 0.86f)
                            }
                        }
                    }
                    is MathNode.Sqrt -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 1.dp)
                        ) {
                            if (node.index != null) {
                                Box(modifier = Modifier.padding(bottom = 10.dp)) {
                                    MathNodeListRow(node.index, color, fontSize * 0.62f)
                                }
                            }
                            Text(
                                text = "√",
                                color = color,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = fontSize * 1.18f
                            )
                            Box(
                                modifier = Modifier
                                    .drawBehind {
                                        drawLine(
                                            color = color,
                                            start = Offset(0f, 1.5.dp.toPx()),
                                            end = Offset(size.width, 1.5.dp.toPx()),
                                            strokeWidth = 1.3.dp.toPx()
                                        )
                                    }
                                    .padding(top = 2.dp, start = 1.dp, end = 2.dp)
                            ) {
                                MathNodeListRow(node.radicand, color, fontSize * 0.94f)
                            }
                        }
                    }
                    is MathNode.Boxed -> {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.3.dp, color, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            MathNodeListRow(node.inner, color, fontSize)
                        }
                    }
                    is MathNode.TextRun -> Unit
                }
            }
        }
    }
}

private fun AnnotatedString.Builder.appendMarkdownBold(input: String) {
    var i = 0
    var bold = false
    while (i < input.length) {
        if (i + 1 < input.length && input[i] == '*' && input[i + 1] == '*') {
            bold = !bold
            i += 2
            continue
        }
        val next = input.indexOf("**", i).takeIf { it >= 0 } ?: input.length
        val slice = input.substring(i, next)
        if (bold) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(slice) }
        } else {
            append(slice)
        }
        i = next
    }
}

private fun AnnotatedString.Builder.appendMathToAnnotated(nodes: List<MathNode>, baseSize: TextUnit) {
    nodes.forEach { node ->
        when (node) {
            is MathNode.TextRun -> appendTextRun(node, baseSize)
            is MathNode.Fraction -> {
                append("(")
                appendMathToAnnotated(node.num, baseSize)
                append(" / ")
                appendMathToAnnotated(node.den, baseSize)
                append(")")
            }
            is MathNode.Sqrt -> {
                append("√(")
                appendMathToAnnotated(node.radicand, baseSize)
                append(")")
            }
            is MathNode.Boxed -> appendMathToAnnotated(node.inner, baseSize)
        }
    }
}

private fun AnnotatedString.Builder.appendTextRun(run: MathNode.TextRun, baseSize: TextUnit) {
    val style = when {
        run.isSup -> SpanStyle(
            fontSize = baseSize * 0.72f,
            baselineShift = BaselineShift.Superscript,
            fontWeight = if (run.isBold) FontWeight.Bold else FontWeight.Medium
        )
        run.isSub -> SpanStyle(
            fontSize = baseSize * 0.72f,
            baselineShift = BaselineShift.Subscript,
            fontWeight = if (run.isBold) FontWeight.Bold else FontWeight.Normal
        )
        run.isBold -> SpanStyle(fontWeight = FontWeight.Bold)
        run.isItalic -> SpanStyle(fontStyle = FontStyle.Italic)
        else -> SpanStyle()
    }
    withStyle(style) { append(run.text) }
}

private fun splitTopLevelSegments(input: String): List<TopSegment> {
    val result = mutableListOf<TopSegment>()
    var i = 0
    val len = input.length
    val prose = StringBuilder()

    fun flushProse() {
        val text = prose.toString().trim()
        if (text.isNotEmpty()) {
            text.split(Regex("\n{2,}")).forEach { para ->
                val trimmed = para.trim()
                if (trimmed.isNotEmpty()) {
                    result.add(TopSegment.ProseParagraph(trimmed))
                }
            }
        }
        prose.clear()
    }

    while (i < len) {
        when {
            input.startsWith("$$", i) -> {
                val end = input.indexOf("$$", i + 2)
                if (end > i + 2) {
                    flushProse()
                    result.add(TopSegment.DisplayMath(input.substring(i + 2, end).trim()))
                    i = end + 2
                } else {
                    prose.append(input[i])
                    i++
                }
            }
            input.startsWith("\\[", i) -> {
                val end = input.indexOf("\\]", i + 2)
                if (end > i + 2) {
                    flushProse()
                    result.add(TopSegment.DisplayMath(input.substring(i + 2, end).trim()))
                    i = end + 2
                } else {
                    prose.append(input[i])
                    i++
                }
            }
            else -> {
                prose.append(input[i])
                i++
            }
        }
    }
    flushProse()
    return result
}

private fun splitInlineMath(input: String): List<InlineChunk> {
    val result = mutableListOf<InlineChunk>()
    var i = 0
    val len = input.length
    val plain = StringBuilder()

    fun flushPlain() {
        if (plain.isNotEmpty()) {
            result.add(InlineChunk.Plain(plain.toString()))
            plain.clear()
        }
    }

    while (i < len) {
        when {
            input.startsWith("\\(", i) -> {
                val end = input.indexOf("\\)", i + 2)
                if (end > i + 2) {
                    flushPlain()
                    result.add(InlineChunk.InlineMath(input.substring(i + 2, end).trim()))
                    i = end + 2
                } else {
                    plain.append(input[i])
                    i++
                }
            }
            input[i] == '$' && (i == 0 || input[i - 1] != '\\') -> {
                val end = input.indexOf('$', i + 1)
                if (end > i + 1 && !input.substring(i + 1, end).contains('\n')) {
                    flushPlain()
                    result.add(InlineChunk.InlineMath(input.substring(i + 1, end).trim()))
                    i = end + 1
                } else {
                    plain.append(input[i])
                    i++
                }
            }
            else -> {
                plain.append(input[i])
                i++
            }
        }
    }
    flushPlain()
    return result
}

private fun parseMathNodes(latex: String): List<MathNode> {
    val nodes = mutableListOf<MathNode>()
    var i = 0
    val len = latex.length

    fun readBraced(): Pair<String, Int>? {
        while (i < len && latex[i] == ' ') i++
        if (i >= len || latex[i] != '{') return null
        var depth = 0
        val start = i + 1
        while (i < len) {
            when (latex[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) {
                        val content = latex.substring(start, i)
                        return content to (i + 1)
                    }
                }
            }
            i++
        }
        return null
    }

    fun readScriptArg(): String {
        while (i < len && latex[i] == ' ') i++
        if (i >= len) return ""
        return if (latex[i] == '{') {
            val braced = readBraced()
            if (braced != null) {
                i = braced.second
                braced.first
            } else {
                ""
            }
        } else if (latex[i] == '\\') {
            val start = i
            i++
            while (i < len && latex[i].isLetter()) i++
            latex.substring(start, i)
        } else {
            val ch = latex[i].toString()
            i++
            ch
        }
    }

    while (i < len) {
        val ch = latex[i]
        when {
            ch == '\\' -> {
                val cmdStart = i + 1
                if (cmdStart >= len) break
                if (!latex[cmdStart].isLetter()) {
                    val sym = when (latex[cmdStart]) {
                        ',', ';', ':' -> " "
                        '!' -> ""
                        ' ' -> " "
                        '{', '}' -> latex[cmdStart].toString()
                        else -> latex[cmdStart].toString()
                    }
                    if (sym.isNotEmpty()) nodes.add(MathNode.TextRun(sym))
                    i += 2
                    continue
                }
                var j = cmdStart
                while (j < len && latex[j].isLetter()) j++
                val cmd = latex.substring(cmdStart, j)
                i = j

                when (cmd) {
                    "frac", "dfrac", "tfrac" -> {
                        val num = readBraced()
                        if (num != null) i = num.second
                        val den = readBraced()
                        if (den != null) i = den.second
                        if (num != null && den != null) {
                            nodes.add(MathNode.Fraction(parseMathNodes(num.first), parseMathNodes(den.first)))
                        }
                    }
                    "sqrt" -> {
                        var indexNodes: List<MathNode>? = null
                        while (i < len && latex[i] == ' ') i++
                        if (i < len && latex[i] == '[') {
                            val closeBracket = latex.indexOf(']', i + 1)
                            if (closeBracket > i) {
                                indexNodes = parseMathNodes(latex.substring(i + 1, closeBracket))
                                i = closeBracket + 1
                            }
                        }
                        val rad = readBraced()
                        if (rad != null) {
                            i = rad.second
                            nodes.add(MathNode.Sqrt(parseMathNodes(rad.first), indexNodes))
                        }
                    }
                    "boxed" -> {
                        val inner = readBraced()
                        if (inner != null) {
                            i = inner.second
                            nodes.add(MathNode.Boxed(parseMathNodes(inner.first)))
                        }
                    }
                    "ce" -> {
                        val chem = readBraced()
                        if (chem != null) {
                            i = chem.second
                            nodes.addAll(parseChemicalFormula(chem.first))
                        }
                    }
                    "text", "mathrm", "operatorname", "textrm" -> {
                        val inner = readBraced()
                        if (inner != null) {
                            i = inner.second
                            nodes.add(MathNode.TextRun(inner.first))
                        }
                    }
                    "mathbf", "textbf" -> {
                        val inner = readBraced()
                        if (inner != null) {
                            i = inner.second
                            nodes.add(MathNode.TextRun(inner.first, isBold = true))
                        }
                    }
                    "left", "right", "displaystyle", "limits" -> {
                        // Skip layout hints cleanly
                    }
                    else -> {
                        val symbol = LATEX_SYMBOLS[cmd]
                        if (symbol != null) {
                            nodes.add(MathNode.TextRun(symbol))
                        } else {
                            nodes.add(MathNode.TextRun(cmd))
                        }
                    }
                }
            }
            ch == '^' -> {
                i++
                val arg = readScriptArg()
                val resolved = parseMathNodes(arg).joinToString("") {
                    if (it is MathNode.TextRun) it.text else ""
                }
                if (resolved.isNotEmpty()) {
                    nodes.add(MathNode.TextRun(resolved, isSup = true))
                }
            }
            ch == '_' -> {
                i++
                val arg = readScriptArg()
                val resolved = parseMathNodes(arg).joinToString("") {
                    if (it is MathNode.TextRun) it.text else ""
                }
                if (resolved.isNotEmpty()) {
                    nodes.add(MathNode.TextRun(resolved, isSub = true))
                }
            }
            ch == '{' || ch == '}' -> {
                i++
            }
            else -> {
                val start = i
                i++
                while (i < len && latex[i] !in charArrayOf('\\', '^', '_', '{', '}')) i++
                nodes.add(MathNode.TextRun(latex.substring(start, i)))
            }
        }
    }
    return nodes
}

private fun parseChemicalFormula(raw: String): List<MathNode> {
    val result = mutableListOf<MathNode>()
    val normalized = raw
        .replace("<=>", " ⇌ ")
        .replace("<->", " ↔ ")
        .replace("->", " → ")
        .replace("<-", " ← ")
        .replace("=>", " ⇒ ")
        .replace(Regex("\\s+"), " ")
        .trim()

    var i = 0
    val len = normalized.length
    var prevWasLetterOrParen = false

    while (i < len) {
        val ch = normalized[i]
        when {
            ch == '^' -> {
                i++
                val sup = StringBuilder()
                if (i < len && normalized[i] == '{') {
                    val end = normalized.indexOf('}', i + 1)
                    if (end > i) {
                        sup.append(normalized.substring(i + 1, end))
                        i = end + 1
                    }
                } else {
                    while (i < len && (normalized[i].isDigit() || normalized[i] == '+' || normalized[i] == '-')) {
                        sup.append(normalized[i])
                        i++
                    }
                }
                if (sup.isNotEmpty()) {
                    result.add(MathNode.TextRun(sup.toString().replace("-", "−"), isSup = true))
                }
                prevWasLetterOrParen = false
            }
            ch.isDigit() && prevWasLetterOrParen -> {
                val sub = StringBuilder()
                while (i < len && normalized[i].isDigit()) {
                    sub.append(normalized[i])
                    i++
                }
                result.add(MathNode.TextRun(sub.toString(), isSub = true))
                prevWasLetterOrParen = false
            }
            else -> {
                result.add(MathNode.TextRun(ch.toString()))
                prevWasLetterOrParen = ch.isLetter() || ch == ')' || ch == ']'
                i++
            }
        }
    }
    return result
}

private val LATEX_SYMBOLS = mapOf(
    "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ",
    "epsilon" to "ε", "varepsilon" to "ε", "zeta" to "ζ", "eta" to "η",
    "theta" to "θ", "iota" to "ι", "kappa" to "κ", "lambda" to "λ",
    "mu" to "μ", "nu" to "ν", "xi" to "ξ", "pi" to "π", "rho" to "ρ",
    "sigma" to "σ", "tau" to "τ", "phi" to "φ", "varphi" to "ϕ",
    "chi" to "χ", "psi" to "ψ", "omega" to "ω",
    "Gamma" to "Γ", "Delta" to "Δ", "Theta" to "Θ", "Lambda" to "Λ",
    "Xi" to "Ξ", "Pi" to "Π", "Sigma" to "Σ", "Phi" to "Φ", "Omega" to "Ω",
    "times" to "×", "div" to "÷", "pm" to "±", "mp" to "∓",
    "cdot" to "·", "ast" to "∗", "circ" to "°", "degree" to "°",
    "leq" to "≤", "le" to "≤", "geq" to "≥", "ge" to "≥",
    "neq" to "≠", "ne" to "≠", "approx" to "≈", "equiv" to "≡",
    "sim" to "∼", "propto" to "∝",
    "to" to "→", "rightarrow" to "→", "leftarrow" to "←",
    "leftrightarrow" to "↔", "rightleftharpoons" to "⇌",
    "Rightarrow" to "⇒", "Leftarrow" to "⇐", "Leftrightarrow" to "⇔",
    "infty" to "∞", "partial" to "∂", "nabla" to "∇",
    "int" to "∫", "iint" to "∬", "sum" to "∑", "prod" to "∏",
    "lim" to "lim", "ln" to "ln", "log" to "log",
    "sin" to "sin", "cos" to "cos", "tan" to "tan",
    "csc" to "csc", "sec" to "sec", "cot" to "cot",
    "quad" to "   ", "qquad" to "     ",
    "forall" to "∀", "exists" to "∃", "in" to "∈", "notin" to "∉",
    "subset" to "⊂", "subseteq" to "⊆", "cup" to "∪", "cap" to "∩",
    "angle" to "∠", "perp" to "⊥", "parallel" to "∥", "triangle" to "△",
    "therefore" to "∴", "because" to "∵", "dots" to "…", "cdots" to "⋯",
    "prime" to "′"
)
