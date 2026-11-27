package com.ufo.dossier.feature.archive

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.preview.PreviewFixtures

// Archive with one case of each status (in progress, declassified, new) and a resume target.
// The empty-progress archive is CaseArchivePreview, which the screenshot tests also use.

@Preview(name = "Archive Mixed progress", showBackground = true, widthDp = 412, heightDp = 892)
@Preview(name = "Archive Mixed progress tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
fun CaseArchiveMixedProgressPreview() {
    FieldTerminalTheme {
        CaseArchiveScreen(
            scenarios = PreviewFixtures.catalog.all,
            savedStates = PreviewFixtures.mixedArchive(),
            recentCaseIds = listOf(PreviewFixtures.hangar18.id, PreviewFixtures.rendlesham.id),
            onSelectCase = {},
        )
    }
}
