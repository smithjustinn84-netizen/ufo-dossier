package com.ufo.dossier.core.assets

import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import kotlin.test.Test
import kotlin.test.assertTrue

/** Every asset key a curated scenario names is bundled, and every bundled asset is used. */
class ScenarioAssetIntegrityTest {

    private val catalog = CuratedScenarioCatalog()

    @Test
    fun everyAssetKeyInCuratedScenariosIsBundled() {
        val validAssets = DossierAssetRegistry.allKeys.toSet()
        catalog.all.forEach { scenario ->
            val unknown = assetKeysOf(scenario).filter { it !in validAssets }
            assertTrue(unknown.isEmpty(), "Unknown asset keys in ${scenario.id}: $unknown")
        }
    }

    @Test
    fun allBundledAssetsAreUsedAcrossCuratedScenarios() {
        val usedAssets = catalog.all.flatMapTo(mutableSetOf()) { assetKeysOf(it) }
        val missing = DossierAssetRegistry.allKeys.filter { it !in usedAssets }
        assertTrue(missing.isEmpty(), "Unused bundled assets: $missing")
    }

    private fun assetKeysOf(scenario: CaseScenario): Set<String> = buildSet {
        add(scenario.initialSceneAssetKey)
        scenario.scenes.forEach { scene ->
            add(scene.sceneAssetKey)
            scene.hotspots.forEach { hs ->
                hs.portraitAssetKey?.let(::add)
                hs.artifactAssetKey?.let(::add)
            }
        }
        scenario.panels.forEach { panel ->
            panel.identityCards.forEach { card -> add(card.portraitAssetKey) }
        }
    }
}
