package com.ufo.dossier.core.designsystem.text

import androidx.compose.ui.text.AnnotatedString
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RedactedTextFormatterTest {

    private val bar = " ██████████ "

    private fun AnnotatedString.highlighted(): List<String> =
        spanStyles.filter { it.item.background == FieldTerminalColors.AmberPhosphor }
            .map { text.substring(it.start, it.end) }

    private fun AnnotatedString.censored(): Int =
        spanStyles.count { it.item.background == FieldTerminalColors.CensorBarBlack }

    @Test
    fun plainTextPassesThroughUnchanged() {
        val out = formatRedactedAnnotatedText("Witness saw lights.")
        assertEquals("Witness saw lights.", out.text)
        assertEquals(0, out.censored())
    }

    @Test
    fun emptyInputProducesEmptyText() {
        assertEquals("", formatRedactedAnnotatedText("").text)
    }

    @Test
    fun everyRedactedMarkerBecomesACensorBarIncludingAdjacentOnes() {
        val out = formatRedactedAnnotatedText("[REDACTED]Agent [REDACTED][REDACTED] fled.")
        assertEquals("${bar}Agent $bar$bar fled.", out.text)
        assertEquals(3, out.censored())
        assertFalse(out.text.contains("REDACTED"))
    }

    @Test
    fun revealedTokensAreHighlightedCaseInsensitivelyKeepingSourceCasing() {
        val out = formatRedactedAnnotatedText(
            raw = "Drop of 1.4 Seconds; radar lost it after 1.4 seconds.",
            revealedTokens = listOf("1.4 seconds"),
        )
        assertEquals(listOf(" 1.4 Seconds ", " 1.4 seconds "), out.highlighted())
    }

    @Test
    fun earliestOfSeveralTokensWinsAndBlankTokensAreIgnored() {
        val out = formatRedactedAnnotatedText(
            raw = "Vance met Gray at [REDACTED] then Vance left.",
            revealedTokens = listOf("", "  ", "Gray", "Vance"),
        )
        assertEquals(listOf(" Vance ", " Gray ", " Vance "), out.highlighted())
        assertEquals(1, out.censored())
    }

    @Test
    fun tokensAreNotMatchedAcrossARedactionBar() {
        val out = formatRedactedAnnotatedText("Pro[REDACTED]ject", revealedTokens = listOf("Project"))
        assertTrue(out.highlighted().isEmpty())
    }
}
