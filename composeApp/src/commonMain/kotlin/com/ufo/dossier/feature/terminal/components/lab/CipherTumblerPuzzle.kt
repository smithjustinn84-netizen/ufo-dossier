package com.ufo.dossier.feature.terminal.components.lab

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.rememberShakeOffsetPx
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.ui.IntListSaver
import com.ufo.dossier.domain.model.BenchPuzzleSpec
import com.ufo.dossier.domain.puzzle.CipherAttemptResult
import com.ufo.dossier.domain.puzzle.LabPuzzleLogic

@Composable
internal fun CipherTumblerPuzzle(
    id: String,
    puzzle: BenchPuzzleSpec,
    onSolve: () -> Unit,
    onDirectiveTap: () -> Unit,
    onErrorCue: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val targetCode = puzzle.cipherCode.uppercase().padEnd(4, '0').take(4)
    val wheelChars = remember(targetCode, puzzle.rotorCharset) {
        (puzzle.rotorCharset.uppercase() + targetCode)
            .toList()
            .distinct()
            .sorted()
    }
    val maxAttempts = puzzle.maxAttempts.coerceIn(4, 8)

    var rotorIndices by rememberSaveable(id, stateSaver = IntListSaver) { mutableStateOf(listOf(0, 0, 0, 0)) }
    var attempts by rememberSaveable(id, stateSaver = CipherAttemptsSaver) {
        mutableStateOf<List<CipherAttemptResult>>(emptyList())
    }
    var decrypted by rememberSaveable(id) { mutableStateOf(false) }
    var failShakeEpoch by remember(id) { mutableIntStateOf(0) }
    val shakeOffsetPx = rememberShakeOffsetPx(triggerKey = failShakeEpoch, amplitudePx = 12f)

    val enteredCode = rotorIndices.map { wheelChars[it % wheelChars.size] }.joinToString("")
    val attemptsLeft = (maxAttempts - attempts.size).coerceAtLeast(0)
    val isLockedOut = !decrypted && attemptsLeft == 0

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        // Intel constraints card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FieldTerminalColors.MatteCharcoal,
            shape = RoundedCornerShape(3.dp),
            border = BorderStroke(1.dp, FieldTerminalColors.AmberPhosphorMuted),
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "INTEL CONSTRAINTS // ${puzzle.cipherClue}",
                    style = MaterialTheme.typography.labelMedium,
                    color = FieldTerminalColors.AmberPhosphor,
                )
                Text(
                    text = "WHEEL GLYPHS: ${wheelChars.joinToString(
                        " · ",
                    )}  |  ● EXACT = right slot · ◐ SHIFT = wrong slot",
                    style = MaterialTheme.typography.labelSmall,
                    color = FieldTerminalColors.TerminalTextMuted,
                )
            }
        }

        // Attempts meter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = when {
                    decrypted -> "CLEARANCE KEY VERIFIED ✓"
                    isLockedOut -> "SECURITY LOCKOUT — PURGE REQUIRED"
                    else -> "PROBES REMAINING: $attemptsLeft / $maxAttempts"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    decrypted -> FieldTerminalColors.NominalPhosphor
                    isLockedOut || attemptsLeft <= 1 -> FieldTerminalColors.RedactedCrimson
                    else -> FieldTerminalColors.AgedManila
                },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(maxAttempts) { pipIdx ->
                    val used = pipIdx < attempts.size
                    val color = when {
                        decrypted -> FieldTerminalColors.NominalPhosphor
                        used -> FieldTerminalColors.RedactedCrimson
                        else -> FieldTerminalColors.AmberPhosphor
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(color.copy(alpha = if (used && !decrypted) 0.45f else 0.9f)),
                    )
                }
            }
        }

        // 4 Mechanical Rotors (no individual dial spoilers!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = shakeOffsetPx.value },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            rotorIndices.forEachIndexed { idx, wheelIdx ->
                val currentChar = wheelChars[wheelIdx % wheelChars.size]
                val borderTint = when {
                    decrypted -> FieldTerminalColors.NominalPhosphor
                    isLockedOut -> FieldTerminalColors.RedactedCrimson
                    else -> FieldTerminalColors.AmberPhosphor
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(FieldTerminalColors.MatteCharcoal)
                        .border(1.4.dp, borderTint, RoundedCornerShape(4.dp))
                        .clickable(enabled = !decrypted && !isLockedOut, role = Role.Button) {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onDirectiveTap()
                            rotorIndices = rotorIndices.toMutableList().also {
                                it[idx] = (wheelIdx + 1) % wheelChars.size
                            }
                        }
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "▲",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!decrypted &&
                            !isLockedOut
                        ) {
                            FieldTerminalColors.AmberPhosphor
                        } else {
                            FieldTerminalColors.TerminalTextMuted
                        },
                        modifier = Modifier
                            .clickable(enabled = !decrypted && !isLockedOut, role = Role.Button) {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onDirectiveTap()
                                rotorIndices = rotorIndices.toMutableList().also {
                                    it[idx] = (wheelIdx + 1) % wheelChars.size
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                    )
                    AnimatedContent(
                        targetState = currentChar,
                        transitionSpec = {
                            (slideInVertically(tween(120)) { it / 2 } + fadeIn(tween(100)))
                                .togetherWith(slideOutVertically(tween(100)) { -it / 2 } + fadeOut(tween(80)))
                        },
                        label = "cipherDialChar",
                    ) { char ->
                        Text(
                            text = char.toString(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = when {
                                decrypted -> FieldTerminalColors.NominalPhosphor
                                isLockedOut -> FieldTerminalColors.RedactedCrimson
                                else -> FieldTerminalColors.AgedManila
                            },
                        )
                    }
                    Text(
                        text = "▼",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!decrypted &&
                            !isLockedOut
                        ) {
                            FieldTerminalColors.AmberPhosphor
                        } else {
                            FieldTerminalColors.TerminalTextMuted
                        },
                        modifier = Modifier
                            .clickable(enabled = !decrypted && !isLockedOut, role = Role.Button) {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onDirectiveTap()
                                rotorIndices = rotorIndices.toMutableList().also {
                                    it[idx] = (wheelIdx - 1 + wheelChars.size) % wheelChars.size
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                    )
                }
            }
        }

        // Decryption Audit History (Mastermind Exact / Shift parity table)
        if (attempts.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = FieldTerminalColors.MatteCharcoal,
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "DECRYPTION AUDIT LOG",
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldTerminalColors.TerminalTextMuted,
                    )
                    attempts.forEachIndexed { idx, entry ->
                        val misses = (4 - entry.exactMatches - entry.shiftedMatches).coerceAtLeast(0)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "#${idx + 1}  [ ${entry.guess.toList().joinToString(" ")} ]",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (entry.isSolved) {
                                    FieldTerminalColors.NominalPhosphor
                                } else {
                                    FieldTerminalColors.AgedManila
                                },
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "● ${entry.exactMatches} EXACT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.exactMatches >
                                        0
                                    ) {
                                        FieldTerminalColors.NominalPhosphor
                                    } else {
                                        FieldTerminalColors.TerminalTextMuted
                                    },
                                )
                                Text(
                                    text = "◐ ${entry.shiftedMatches} SHIFT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.shiftedMatches >
                                        0
                                    ) {
                                        FieldTerminalColors.AmberPhosphor
                                    } else {
                                        FieldTerminalColors.TerminalTextMuted
                                    },
                                )
                                Text(
                                    text = "○ $misses",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FieldTerminalColors.TerminalTextMuted,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Primary action button: Test probe, Purge Lockout, or Decrypt
        when {
            decrypted -> {
                LabUnlockButton(
                    enabled = true,
                    activeText = "DECRYPT RECORD [$targetCode]",
                    lockedText = "",
                    onClick = onSolve,
                )
            }

            isLockedOut -> {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onDirectiveTap()
                        attempts = emptyList()
                        rotorIndices = listOf(0, 0, 0, 0)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieldTerminalColors.RedactedCrimson,
                        contentColor = FieldTerminalColors.AgedManila,
                    ),
                ) {
                    Text(
                        text = "PURGE LOCKOUT & RETRY CIPHER",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            else -> {
                val duplicateGuess = attempts.any { it.guess == enteredCode }
                Button(
                    onClick = {
                        val result = LabPuzzleLogic.evaluateCipherAttempt(enteredCode, targetCode)
                        attempts = attempts + result
                        if (result.isSolved) {
                            decrypted = true
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                            onDirectiveTap()
                        } else {
                            failShakeEpoch++
                            haptic.performHapticFeedback(HapticFeedbackType.Reject)
                            onErrorCue()
                        }
                    },
                    enabled = !duplicateGuess,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieldTerminalColors.AmberPhosphor,
                        contentColor = FieldTerminalColors.MatteCharcoal,
                        disabledContainerColor = FieldTerminalColors.TerminalPanelRaised,
                        disabledContentColor = FieldTerminalColors.TerminalTextMuted,
                    ),
                ) {
                    Text(
                        text = if (duplicateGuess) {
                            "KEY [$enteredCode] ALREADY TESTED"
                        } else {
                            "TEST PROBE [$enteredCode] ($attemptsLeft LEFT)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

/** Flattens each attempt to four saveable primitives so the guess history survives rotation. */
private val CipherAttemptsSaver = listSaver<List<CipherAttemptResult>, Any>(
    save = { attempts ->
        attempts.flatMap { listOf(it.guess, it.exactMatches, it.shiftedMatches, it.isSolved) }
    },
    restore = { flat ->
        flat.chunked(4).map { fields ->
            CipherAttemptResult(
                guess = fields[0] as String,
                exactMatches = fields[1] as Int,
                shiftedMatches = fields[2] as Int,
                isSolved = fields[3] as Boolean,
            )
        }
    },
)
