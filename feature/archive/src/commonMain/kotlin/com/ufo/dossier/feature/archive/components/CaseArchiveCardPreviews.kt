package com.ufo.dossier.feature.archive.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.preview.PreviewFixtures
import com.ufo.dossier.domain.model.CaseRank

// One archive card per status. Fixtures: core/ui/preview/PreviewFixtures.kt.

@Composable
private fun CardFrame(content: @Composable () -> Unit) {
    FieldTerminalTheme {
        Column(
            modifier = Modifier.background(FieldTerminalColors.MatteCharcoal).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}

@Preview(name = "Card New", widthDp = 412, heightDp = 320)
@Composable
fun CaseArchiveCardNewPreview() = CardFrame {
    CaseArchiveCard(
        scenario = PreviewFixtures.hangar18,
        savedState = null,
        onOpen = {},
        isPrimaryAction = true,
    )
}

@Preview(name = "Card In progress", widthDp = 412, heightDp = 360)
@Composable
fun CaseArchiveCardInProgressPreview() = CardFrame {
    CaseArchiveCard(
        scenario = PreviewFixtures.hangar18,
        savedState = PreviewFixtures.midInvestigation(),
        onOpen = {},
        isPrimaryAction = true,
    )
}

@Preview(name = "Card Declassified", widthDp = 412, heightDp = 360)
@Composable
fun CaseArchiveCardDeclassifiedPreview() = CardFrame {
    CaseArchiveCard(
        scenario = PreviewFixtures.rendlesham,
        savedState = PreviewFixtures.closed(PreviewFixtures.rendlesham, CaseRank.A),
        onOpen = {},
    )
}
