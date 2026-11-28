package com.ufo.dossier.domain.model

data class CaseScenario(
    val id: String,
    val caseCode: String,
    val title: String,
    val subtitle: String,
    val dateLabel: String,
    val locationSummary: String,
    val briefingSummary: String,
    val initialSceneAssetKey: String,
    val initialDispatchNote: String,
    val scenes: List<SceneTableauSpec>,
    val wordPool: List<WordTokenSpec>,
    val panels: List<DeductionPanelSpec>,
    /** In-world opening paragraphs shown once before the first freeze-frame. Empty = no intro. */
    val introduction: List<String> = emptyList(),
) {
    val allHotspots: List<SceneHotspotSpec>
        get() = scenes.flatMap { it.hotspots }

    val totalExtractableWords: Int
        get() = wordPool.size

    fun initialState(): CaseState {
        val firstScene = scenes.first()
        return CaseState(
            schemaVersion = CaseState.CURRENT_SCHEMA_VERSION,
            caseId = id,
            turnNumber = 0,
            activeSceneId = firstScene.id,
            lastDispatchNote = initialDispatchNote,
        )
    }

    fun sceneById(sceneId: String): SceneTableauSpec? = scenes.firstOrNull { it.id == sceneId }

    fun hotspotById(hotspotId: String): Pair<SceneTableauSpec, SceneHotspotSpec>? {
        for (scene in scenes) {
            val spot = scene.hotspots.firstOrNull { it.id == hotspotId }
            if (spot != null) return scene to spot
        }
        return null
    }

    fun wordById(wordId: String): WordTokenSpec? = wordPool.firstOrNull { it.id == wordId }

    fun panelById(panelId: String): DeductionPanelSpec? = panels.firstOrNull { it.id == panelId }

    fun collectedWords(state: CaseState): List<WordTokenSpec> = state.collectedWordIds.mapNotNull { wordById(it) }

    fun uncollectedWordsFor(hotspot: SceneHotspotSpec, state: CaseState): List<WordTokenSpec> {
        if (!hotspot.isWordsUnlocked(state)) return emptyList()
        return hotspot.extractableWordIds
            .filter { it !in state.collectedWordIds }
            .mapNotNull { wordById(it) }
    }

    fun isHotspotComplete(hotspot: SceneHotspotSpec, state: CaseState): Boolean =
        hotspot.id in state.inspectedHotspotIds &&
            hotspot.isWordsUnlocked(state) &&
            hotspot.extractableWordIds.all { it in state.collectedWordIds }

    fun isPanelFilled(panel: DeductionPanelSpec, state: CaseState): Boolean =
        panel.blanks.all { !state.placedWords[it.id].isNullOrBlank() }

    /**
     * The blanks of [panel] split into the groups a partial lock confirms together: one per identity
     * card, or one per prose line.
     */
    fun slotGroups(panel: DeductionPanelSpec): List<List<String>> {
        val segmentGroups = panel.identityCards.map { it.segments } + panel.proseLines
        return segmentGroups
            .map { segments -> segments.filterIsInstance<PanelSegment.Blank>().map { it.slotId } }
            .filter { it.isNotEmpty() }
    }

    /** The groups of [panel] whose every blank holds an expected word. */
    fun correctGroups(panel: DeductionPanelSpec, state: CaseState): List<List<String>> {
        val expected = panel.blanks.associate { it.id to it.expectedWordIds }
        return slotGroups(panel).filter { group ->
            group.all { slotId -> state.placedWords[slotId]?.let { it in expected[slotId].orEmpty() } == true }
        }
    }

    /**
     * Counts exact mistakes in a filled [DeductionPanelSpec] without revealing which blanks failed.
     */
    fun countPanelMistakes(panel: DeductionPanelSpec, state: CaseState): Int = panel.blanks.count { blank ->
        val placed = state.placedWords[blank.id]
        placed == null || placed !in blank.expectedWordIds
    }
}
