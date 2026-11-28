package com.ufo.dossier.core.designsystem.text

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors

/**
 * Formats dossier text containing `[REDACTED]` markers as solid black censor bars
 * and optionally highlights newly declassified evidence tokens (such as `"1.4 seconds"`).
 */
fun formatRedactedAnnotatedText(
    raw: String,
    baseInk: Color = FieldTerminalColors.DossierInk,
    revealedTokens: List<String> = emptyList(),
): AnnotatedString = buildAnnotatedString {
    val token = "[REDACTED]"
    var cursor = 0
    while (cursor < raw.length) {
        val redactedIndex = raw.indexOf(token, startIndex = cursor)
        if (redactedIndex == -1) {
            appendWithDeclassifiedHighlight(
                text = raw.substring(cursor),
                baseInk = baseInk,
                revealedTokens = revealedTokens,
            )
            break
        }
        if (redactedIndex > cursor) {
            appendWithDeclassifiedHighlight(
                text = raw.substring(cursor, redactedIndex),
                baseInk = baseInk,
                revealedTokens = revealedTokens,
            )
        }
        withStyle(
            SpanStyle(
                background = FieldTerminalColors.CensorBarBlack,
                color = FieldTerminalColors.CensorBarBlack,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
            ),
        ) {
            append(" ██████████ ")
        }
        cursor = redactedIndex + token.length
    }
}

private fun AnnotatedString.Builder.appendWithDeclassifiedHighlight(
    text: String,
    baseInk: Color,
    revealedTokens: List<String>,
) {
    if (revealedTokens.isEmpty()) {
        withStyle(SpanStyle(color = baseInk)) { append(text) }
        return
    }
    var index = 0
    while (index < text.length) {
        val nextMatch = revealedTokens
            .filter { it.isNotBlank() }
            .mapNotNull { token ->
                val pos = text.indexOf(token, startIndex = index, ignoreCase = true)
                if (pos >= 0) pos to token.length else null
            }
            .minByOrNull { it.first }

        if (nextMatch == null) {
            withStyle(SpanStyle(color = baseInk)) { append(text.substring(index)) }
            break
        }
        val (matchPos, matchLen) = nextMatch
        if (matchPos > index) {
            withStyle(SpanStyle(color = baseInk)) { append(text.substring(index, matchPos)) }
        }
        withStyle(
            SpanStyle(
                background = FieldTerminalColors.AmberPhosphor,
                color = FieldTerminalColors.MatteCharcoal,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            ),
        ) {
            append(" ${text.substring(matchPos, matchPos + matchLen)} ")
        }
        index = matchPos + matchLen
    }
}
