package com.ufo.dossier.app

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.ufo.dossier.core.audio.TerminalAmbientLifecycleEffect
import com.ufo.dossier.core.audio.TerminalAmbientScene
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.preferences.TerminalPreferences
import com.ufo.dossier.core.preferences.TerminalSettings
import com.ufo.dossier.feature.archive.CaseArchiveRoute
import com.ufo.dossier.feature.settings.SettingsRoute
import com.ufo.dossier.feature.start.UfoSplashRoute
import com.ufo.dossier.feature.start.UfoStartRoute
import com.ufo.dossier.feature.terminal.FieldTerminalRoute
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.koin.compose.getKoin

@Serializable
private sealed interface TerminalNavKey : NavKey {
    @Serializable
    data object Splash : TerminalNavKey

    @Serializable
    data object Start : TerminalNavKey

    @Serializable
    data object Archive : TerminalNavKey

    @Serializable
    data class Terminal(val caseId: String) : TerminalNavKey

    @Serializable
    data object Settings : TerminalNavKey
}

private val terminalNavSavedStateConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(TerminalNavKey.Splash::class, TerminalNavKey.Splash.serializer())
            subclass(TerminalNavKey.Start::class, TerminalNavKey.Start.serializer())
            subclass(TerminalNavKey.Archive::class, TerminalNavKey.Archive.serializer())
            subclass(TerminalNavKey.Terminal::class, TerminalNavKey.Terminal.serializer())
            subclass(TerminalNavKey.Settings::class, TerminalNavKey.Settings.serializer())
        }
    }
}

@Composable
fun FieldTerminalApp() {
    val backStack = rememberNavBackStack(terminalNavSavedStateConfig, TerminalNavKey.Splash)
    val terminalSettings = collectTerminalSettings()
    val openSettings = {
        if (backStack.lastOrNull() != TerminalNavKey.Settings) {
            backStack.add(TerminalNavKey.Settings)
        }
    }

    FieldTerminalTheme(settings = terminalSettings) {
        val activeAudioKey = backStack.lastOrNull { it !is TerminalNavKey.Settings }
        TerminalAmbientLifecycleEffect(
            scene = if (activeAudioKey is TerminalNavKey.Terminal) {
                TerminalAmbientScene.INVESTIGATION
            } else {
                TerminalAmbientScene.TITLE
            },
        )

        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            transitionSpec = {
                (slideInHorizontally(animationSpec = tween(260)) { it / 6 } + fadeIn(tween(220)))
                    .togetherWith(slideOutHorizontally(animationSpec = tween(220)) { -it / 8 } + fadeOut(tween(180)))
            },
            popTransitionSpec = {
                (slideInHorizontally(animationSpec = tween(240)) { -it / 6 } + fadeIn(tween(200)))
                    .togetherWith(slideOutHorizontally(animationSpec = tween(220)) { it / 6 } + fadeOut(tween(180)))
            },
            predictivePopTransitionSpec = {
                (slideInHorizontally(animationSpec = tween(240)) { -it / 6 } + fadeIn(tween(200)))
                    .togetherWith(slideOutHorizontally(animationSpec = tween(220)) { it / 6 } + fadeOut(tween(180)))
            },
            entryProvider = entryProvider {
                entry<TerminalNavKey.Splash> {
                    UfoSplashRoute(
                        onSplashFinished = {
                            if (backStack.lastOrNull() == TerminalNavKey.Splash) {
                                backStack[backStack.lastIndex] = TerminalNavKey.Start
                            }
                        },
                    )
                }
                entry<TerminalNavKey.Start>(
                    metadata = metadata {
                        put(NavDisplay.TransitionKey) {
                            (fadeIn(tween(420)) + scaleIn(initialScale = 0.97f, animationSpec = tween(420)))
                                .togetherWith(fadeOut(tween(280)))
                        }
                    },
                ) {
                    UfoStartRoute(
                        onEnterArchive = {
                            if (backStack.lastOrNull() != TerminalNavKey.Archive) {
                                backStack.add(TerminalNavKey.Archive)
                            }
                        },
                        onResumeCase = { scenario ->
                            val target = TerminalNavKey.Terminal(caseId = scenario.id)
                            if (backStack.lastOrNull() != target) {
                                if (backStack.lastOrNull() != TerminalNavKey.Archive) {
                                    backStack.add(TerminalNavKey.Archive)
                                }
                                backStack.add(target)
                            }
                        },
                        onOpenSettings = openSettings,
                    )
                }
                entry<TerminalNavKey.Archive> {
                    CaseArchiveRoute(
                        onSelectCase = { scenario ->
                            val target = TerminalNavKey.Terminal(caseId = scenario.id)
                            if (backStack.lastOrNull() != target) {
                                backStack.add(target)
                            }
                        },
                        onBackToTitle = {
                            if (backStack.lastOrNull() == TerminalNavKey.Archive && backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                        },
                        onOpenSettings = openSettings,
                    )
                }
                entry<TerminalNavKey.Terminal> { key ->
                    FieldTerminalRoute(
                        caseId = key.caseId,
                        onBackToArchive = {
                            if (backStack.lastOrNull() is TerminalNavKey.Terminal && backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                        },
                        onOpenSettings = openSettings,
                    )
                }
                entry<TerminalNavKey.Settings> {
                    SettingsRoute(
                        onBack = {
                            if (backStack.lastOrNull() == TerminalNavKey.Settings && backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                        },
                    )
                }
            },
        )
    }
}

@Composable
private fun collectTerminalSettings(): TerminalSettings {
    if (LocalInspectionMode.current) return TerminalSettings.Default
    val koin = getKoin()
    val preferencesFlow = remember(koin) {
        koin.getOrNull<TerminalPreferences>()?.settings ?: flowOf(TerminalSettings.Default)
    }
    val settings by preferencesFlow.collectAsStateWithLifecycle(initialValue = TerminalSettings.Default)
    return settings
}
