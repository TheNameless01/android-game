package com.omar.boyandnimo.l10n

/**
 * Pure-Kotlin contextual Arabic letter shaper + Unicode BiDi visual run reorderer
 * for LibGDX BitmapFont rendering, with line-wrapping before visual reordering so
 * multi-line Arabic paragraphs never break reading order or reverse embedded numbers/Latin words.
 */
object ArabicShaper {

    private data class Forms(
        val isolated: Char,
        val finalForm: Char,
        val initial: Char,
        val medial: Char
    ) {
        val connectsForward: Boolean get() = initial != isolated
    }

    // Complete Arabic Presentation Forms-B table (Isolated, Final, Initial, Medial)
    private val LETTERS: Map<Char, Forms> = mapOf(
        '\u0621' to Forms('\uFE80', '\uFE80', '\uFE80', '\uFE80'), // Hamza (non-joining)
        '\u0622' to Forms('\uFE81', '\uFE82', '\uFE81', '\uFE82'), // Alef Madda
        '\u0623' to Forms('\uFE83', '\uFE84', '\uFE83', '\uFE84'), // Alef Hamza Above
        '\u0624' to Forms('\uFE85', '\uFE86', '\uFE85', '\uFE86'), // Waw Hamza
        '\u0625' to Forms('\uFE87', '\uFE88', '\uFE87', '\uFE88'), // Alef Hamza Below
        '\u0626' to Forms('\uFE89', '\uFE8A', '\uFE8B', '\uFE8C'), // Yeh Hamza
        '\u0627' to Forms('\uFE8D', '\uFE8E', '\uFE8D', '\uFE8E'), // Alef
        '\u0628' to Forms('\uFE8F', '\uFE90', '\uFE91', '\uFE92'), // Beh
        '\u0629' to Forms('\uFE93', '\uFE94', '\uFE93', '\uFE94'), // Teh Marbuta
        '\u062A' to Forms('\uFE95', '\uFE96', '\uFE97', '\uFE98'), // Teh
        '\u062B' to Forms('\uFE99', '\uFE9A', '\uFE9B', '\uFE9C'), // Theh
        '\u062C' to Forms('\uFE9D', '\uFE9E', '\uFE9F', '\uFEA0'), // Jeem
        '\u062D' to Forms('\uFEA1', '\uFEA2', '\uFEA3', '\uFEA4'), // Hah
        '\u062E' to Forms('\uFEA5', '\uFEA6', '\uFEA7', '\uFEA8'), // Khah
        '\u062F' to Forms('\uFEA9', '\uFEAA', '\uFEA9', '\uFEAA'), // Dal
        '\u0630' to Forms('\uFEAB', '\uFEAC', '\uFEAB', '\uFEAC'), // Thal
        '\u0631' to Forms('\uFEAD', '\uFEAE', '\uFEAD', '\uFEAE'), // Reh
        '\u0632' to Forms('\uFEAF', '\uFEB0', '\uFEAF', '\uFEB0'), // Zain
        '\u0633' to Forms('\uFEB1', '\uFEB2', '\uFEB3', '\uFEB4'), // Seen
        '\u0634' to Forms('\uFEB5', '\uFEB6', '\uFEB7', '\uFEB8'), // Sheen
        '\u0635' to Forms('\uFEB9', '\uFEBA', '\uFEBB', '\uFEBC'), // Sad
        '\u0636' to Forms('\uFEBD', '\uFEBE', '\uFEBF', '\uFEC0'), // Dad
        '\u0637' to Forms('\uFEC1', '\uFEC2', '\uFEC3', '\uFEC4'), // Tah
        '\u0638' to Forms('\uFEC5', '\uFEC6', '\uFEC7', '\uFEC8'), // Zah
        '\u0639' to Forms('\uFEC9', '\uFECA', '\uFECB', '\uFECC'), // Ain
        '\u063A' to Forms('\uFECD', '\uFECE', '\uFECF', '\uFED0'), // Ghain
        '\u0640' to Forms('\u0640', '\u0640', '\u0640', '\u0640'), // Tatweel
        '\u0641' to Forms('\uFED1', '\uFED2', '\uFED3', '\uFED4'), // Feh
        '\u0642' to Forms('\uFED5', '\uFED6', '\uFED7', '\uFED8'), // Qaf
        '\u0643' to Forms('\uFED9', '\uFEDA', '\uFEDB', '\uFEDC'), // Kaf
        '\u0644' to Forms('\uFEDD', '\uFEDE', '\uFEDF', '\uFEE0'), // Lam
        '\u0645' to Forms('\uFEE1', '\uFEE2', '\uFEE3', '\uFEE4'), // Meem
        '\u0646' to Forms('\uFEE5', '\uFEE6', '\uFEE7', '\uFEE8'), // Noon
        '\u0647' to Forms('\uFEE9', '\uFEEA', '\uFEEB', '\uFEEC'), // Heh
        '\u0648' to Forms('\uFEED', '\uFEEE', '\uFEED', '\uFEEE'), // Waw
        '\u0649' to Forms('\uFEEF', '\uFEF0', '\uFEEF', '\uFEF0'), // Alef Maksura
        '\u064A' to Forms('\uFEF1', '\uFEF2', '\uFEF3', '\uFEF4')  // Yeh
    )

    private val LAM_ALEF_LIGATURES: Map<Char, Pair<Char, Char>> = mapOf(
        '\u0622' to ('\uFEF5' to '\uFEF6'), // Lam + Alef Madda
        '\u0623' to ('\uFEF7' to '\uFEF8'), // Lam + Alef Hamza Above
        '\u0625' to ('\uFEF9' to '\uFEFA'), // Lam + Alef Hamza Below
        '\u0627' to ('\uFEFB' to '\uFEFC')  // Lam + Alef
    )

    private val MIRRORED_CHARS: Map<Char, Char> = mapOf(
        '(' to ')', ')' to '(',
        '[' to ']', ']' to '[',
        '{' to '}', '}' to '{',
        '«' to '»', '»' to '«',
        '<' to '>', '>' to '<'
    )

    fun isArabicLetter(ch: Char): Boolean = LETTERS.containsKey(ch)

    fun isTransparentDiacritic(ch: Char): Boolean =
        ch in '\u064B'..'\u065F' || ch == '\u0670'

    fun containsArabic(text: String): Boolean =
        text.any { it in '\u0600'..'\u06FF' || it in '\uFB50'..'\uFEFF' }

    /**
     * Shapes Arabic letters into contextual connected forms (including Lam-Alef ligatures)
     * in logical order (first char = right-most glyph).
     */
    fun shapeLogical(input: String): String {
        if (input.isEmpty()) return input

        // Strip transparent tashkeel when computing neighbor connectivity, re-attaching after base glyph
        data class Token(val base: Char, val diacritics: String)
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            val sb = StringBuilder()
            var j = i + 1
            while (j < input.length && isTransparentDiacritic(input[j])) {
                sb.append(input[j])
                j++
            }
            tokens.add(Token(ch, sb.toString()))
            i = j
        }

        val out = StringBuilder(input.length)
        var idx = 0
        while (idx < tokens.size) {
            val cur = tokens[idx]
            val curForms = LETTERS[cur.base]
            if (curForms == null) {
                out.append(cur.base).append(cur.diacritics)
                idx++
                continue
            }

            val prevConnects = idx > 0 && (LETTERS[tokens[idx - 1].base]?.connectsForward == true)

            // Check Lam + Alef ligature
            if (cur.base == '\u0644' && idx + 1 < tokens.size) {
                val lig = LAM_ALEF_LIGATURES[tokens[idx + 1].base]
                if (lig != null) {
                    val ligGlyph = if (prevConnects) lig.second else lig.first
                    out.append(ligGlyph)
                    out.append(cur.diacritics)
                    out.append(tokens[idx + 1].diacritics)
                    idx += 2
                    continue
                }
            }

            val nextConnects = idx + 1 < tokens.size && LETTERS.containsKey(tokens[idx + 1].base) && curForms.connectsForward
            val shaped = when {
                prevConnects && nextConnects -> curForms.medial
                prevConnects -> curForms.finalForm
                nextConnects -> curForms.initial
                else -> curForms.isolated
            }
            out.append(shaped).append(cur.diacritics)
            idx++
        }
        return out.toString()
    }

    private enum class RunDir { RTL, LTR, NEUTRAL }

    private fun charDir(ch: Char): RunDir = when {
        ch in '\u0600'..'\u06FF' || ch in '\uFB50'..'\uFEFF' -> RunDir.RTL
        ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' -> RunDir.LTR
        else -> RunDir.NEUTRAL
    }

    /**
     * Shapes Arabic glyphs and converts a single logical line into visual left-to-right order
     * for LibGDX BitmapFont rendering, preserving LTR embedded numbers and English names.
     */
    fun shapeAndReorderLine(logicalLine: String): String {
        if (!containsArabic(logicalLine)) return logicalLine

        val shaped = shapeLogical(logicalLine)
        // Group into directional runs
        data class Run(val dir: RunDir, val text: StringBuilder)
        val runs = mutableListOf<Run>()

        for (ch in shaped) {
            val dir = charDir(ch)
            if (runs.isEmpty() || runs.last().dir != dir) {
                runs.add(Run(dir, StringBuilder().append(ch)))
            } else {
                runs.last().text.append(ch)
            }
        }

        // Resolve NEUTRAL runs inside an RTL paragraph base:
        // Neutral between two LTR runs stays LTR (e.g., "3 + 2 = 5", "StarB ❤️"); otherwise RTL.
        val resolved = Array(runs.size) { idx ->
            val r = runs[idx]
            if (r.dir != RunDir.NEUTRAL) {
                r.dir
            } else {
                val prevNonNeutral = (idx - 1 downTo 0).firstOrNull { runs[it].dir != RunDir.NEUTRAL }?.let { runs[it].dir }
                val nextNonNeutral = (idx + 1 until runs.size).firstOrNull { runs[it].dir != RunDir.NEUTRAL }?.let { runs[it].dir }
                if (prevNonNeutral == RunDir.LTR && nextNonNeutral == RunDir.LTR) RunDir.LTR else RunDir.RTL
            }
        }

        // Merge adjacent runs of same resolved direction
        val merged = mutableListOf<Pair<RunDir, String>>()
        for (i in runs.indices) {
            val dir = resolved[i]
            val content = runs[i].text.toString()
            if (merged.isNotEmpty() && merged.last().first == dir) {
                val prev = merged.removeAt(merged.lastIndex)
                merged.add(dir to (prev.second + content))
            } else {
                merged.add(dir to content)
            }
        }

        // In RTL paragraph order: visual order is reversed across runs;
        // inside RTL runs characters are reversed (with bracket mirroring); inside LTR runs characters stay as-is.
        val visual = StringBuilder()
        for (i in merged.indices.reversed()) {
            val (dir, text) = merged[i]
            if (dir == RunDir.LTR) {
                visual.append(text)
            } else {
                for (cIdx in text.length - 1 downTo 0) {
                    val ch = text[cIdx]
                    visual.append(MIRRORED_CHARS[ch] ?: ch)
                }
            }
        }
        return visual.toString()
    }

    /**
     * Word-wraps logical text into lines that fit maxWidthPx using a measure function,
     * then shapes and BiDi-reorders each wrapped line independently.
     */
    fun wrapAndShapeLines(
        logicalText: String,
        maxWidthPx: Float,
        isRtl: Boolean,
        measureVisualWidth: (String) -> Float
    ): List<String> {
        val result = mutableListOf<String>()
        val paragraphs = logicalText.split('\n')

        for (para in paragraphs) {
            if (para.isBlank()) {
                result.add("")
                continue
            }
            val words = para.trim().split(Regex("\\s+"))
            var currentLogical = ""

            for (word in words) {
                val candidateLogical = if (currentLogical.isEmpty()) word else "$currentLogical $word"
                val candidateVisual = if (isRtl) shapeAndReorderLine(candidateLogical) else candidateLogical
                if (measureVisualWidth(candidateVisual) <= maxWidthPx || currentLogical.isEmpty()) {
                    currentLogical = candidateLogical
                } else {
                    result.add(if (isRtl) shapeAndReorderLine(currentLogical) else currentLogical)
                    currentLogical = word
                }
            }
            if (currentLogical.isNotEmpty()) {
                result.add(if (isRtl) shapeAndReorderLine(currentLogical) else currentLogical)
            }
        }
        return result
    }
}
