package com.ufo.dossier.app

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.ufo.dossier.core.audio.TerminalAmbientLifecycleEffect
import com.ufo.dossier.core.audio.TerminalAmbientScene
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.feature.archive.CaseArchiveRoute
import com.ufo.dossier.feature.start.UfoSplashRoute
import com.ufo.dossier.feature.start.UfoStartRoute
import com.ufo.dossier.feature.terminal.FieldTerminalRoute
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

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
}

private val terminalNavSavedStateConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(TerminalNavKey.Splash::class, TerminalNavKey.Splash.serializer())
            subclass(TerminalNavKey.Start::class, TerminalNavKey.Start.serializer())
            subclass(TerminalNavKey.Archive::class, TerminalNavKey.Archive.serializer())
            subclass(TerminalNavKey.Terminal::class, TerminalNavKey.Terminal.serializer())
        }
    }
}

@Composable
fun FieldTerminalApp() {
    val backStack = rememberNavBackStack(terminalNavSavedStateConfig, TerminalNavKey.Splash)

    FieldTerminalTheme {
        TerminalAmbientLifecycleEffect(
            scene = if (backStack.lastOrNull() is TerminalNavKey.Terminal) {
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
                    )
                }
            },
        )
    }
}
