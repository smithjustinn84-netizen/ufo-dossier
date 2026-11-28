package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.RubberStampBadge
import com.ufo.dossier.core.designsystem.shader.manilaPaperGrainBackground
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseState

@Composable
internal fun CaseVictoryCard(caseState: CaseState, onBackToArchive: () -> Unit, onResetCase: () -> Unit) {
    val rank = caseState.finalRank ?: CaseRank.B
    val stampColor = when (rank) {
        CaseRank.S -> FieldTerminalColors.NominalPhosphor
        CaseRank.A -> FieldTerminalColors.AmberPhosphor
        CaseRank.B -> FieldTerminalColors.SkepticalTeal
    }
    val victoryCardShape = RoundedCornerShape(4.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FieldTerminalColors.AgedManila,
        contentColor = FieldTerminalColors.DossierInk,
        shape = victoryCardShape,
        border = BorderStroke(2.dp, FieldTerminalColors.DossierInk),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(victoryCardShape)
                .manilaPaperGrainBackground(baseColor = FieldTerminalColors.AgedManila)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DOSSIER FULLY DECLASSIFIED",
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldTerminalColors.DossierInkMuted,
                    )
                    Text(
                        text = rank.codeName,
                        style = MaterialTheme.typography.titleSmall,
                        color = FieldTerminalColors.DossierInk,
                    )
                }
                RubberStampBadge(
                    text = "${rank.grade}-RANK",
                    tint = stampColor,
                    containerColor = FieldTerminalColors.MatteCharcoal,
                    rotationDegrees = -4f,
                    animateSlam = true,
                    style = MaterialTheme.typography.headlineSmall,
                    borderWidth = 2.dp,
                    horizontalPadding = 10.dp,
                    verticalPadding = 4.dp,
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = FieldTerminalColors.MatteCharcoal,
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.2.dp, stampColor),
            ) {
                Text(
                    text = caseState.verdictSummary.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = FieldTerminalColors.TerminalText,
                    modifier = Modifier.padding(11.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onBackToArchive,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieldTerminalColors.DossierInk,
                        contentColor = FieldTerminalColors.AmberPhosphor,
                    ),
                ) {
                    Text(text = "CASE ARCHIVE", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onResetCase,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(1.5.dp, FieldTerminalColors.DossierInk),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFFDCD2B7),
                        contentColor = FieldTerminalColors.DossierInk,
                    ),
                ) {
                    Text(text = "REPLAY CASE", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
