package com.ufo.dossier.core.ui

import androidx.compose.ui.graphics.Color
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.ArchiveCaseStatus

/** The phosphor colour a case status reads in, everywhere a case is listed. */
fun archiveStatusColor(status: ArchiveCaseStatus): Color = when (status) {
    ArchiveCaseStatus.IN_PROGRESS -> FieldTerminalColors.AmberPhosphor
    ArchiveCaseStatus.NEW -> FieldTerminalColors.TerminalBorder
    ArchiveCaseStatus.DECLASSIFIED -> FieldTerminalColors.NominalPhosphor
}
