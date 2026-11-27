package com.ufo.dossier.core.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.getKoin

/**
 * Synchronizes the looping [TerminalAmbientEngine] with [TerminalAudioRouter.isMuted] and the
 * host [LifecycleOwner] (`ON_START` starts playback, `ON_STOP` or composition disposal pauses it),
 * and crossfades the score whenever [scene] changes.
 *
 * Resolves [TerminalAmbientEngine] optionally from Koin (falling back to [NoOpTerminalAmbientEngine])
 * and no-ops in Compose inspection/preview mode so previews and unit-test compositions never crash.
 */
@Composable
fun TerminalAmbientLifecycleEffect(
    scene: TerminalAmbientScene = TerminalAmbientScene.TITLE,
) {
    if (LocalInspectionMode.current) return

    val koin = getKoin()
    val ambientEngine = remember(koin) {
        koin.getOrNull<TerminalAmbientEngine>() ?: NoOpTerminalAmbientEngine
    }
    val audioRouter = remember(koin) {
        koin.getOrNull<TerminalAudioRouter>()
    } ?: return

    TerminalAmbientLifecycleEffect(
        ambientEngine = ambientEngine,
        audioRouter = audioRouter,
        scene = scene,
    )
}

@Composable
fun TerminalAmbientLifecycleEffect(
    ambientEngine: TerminalAmbientEngine,
    audioRouter: TerminalAudioRouter,
    scene: TerminalAmbientScene = TerminalAmbientScene.TITLE,
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
) {
    val isSoundMuted by audioRouter.isMuted.collectAsStateWithLifecycle()
    val isMusicMuted by audioRouter.isMusicMuted.collectAsStateWithLifecycle()
    val isAmbientMuted = isSoundMuted || isMusicMuted

    val lastApplied = remember { AppliedAmbientState() }
    SideEffect {
        val engineChanged = lastApplied.engine !== ambientEngine
        lastApplied.engine = ambientEngine
        if (engineChanged || lastApplied.isMuted != isAmbientMuted) {
            lastApplied.isMuted = isAmbientMuted
            ambientEngine.setMuted(isAmbientMuted)
        }
        if (engineChanged || lastApplied.scene != scene) {
            lastApplied.scene = scene
            ambientEngine.setScene(scene)
        }
    }

    DisposableEffect(lifecycleOwner, ambientEngine, audioRouter) {
        // Apply current mute state synchronously before ON_START catches up on observer attach.
        ambientEngine.setMuted(audioRouter.isMuted.value || audioRouter.isMusicMuted.value)
        val observer = LifecycleEventObserver { _, event ->
            handleAmbientLifecycleEvent(ambientEngine, event)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            ambientEngine.pause()
        }
    }
}

private class AppliedAmbientState(
    var engine: TerminalAmbientEngine? = null,
    var isMuted: Boolean? = null,
    var scene: TerminalAmbientScene? = null,
)

internal fun handleAmbientLifecycleEvent(
    ambientEngine: TerminalAmbientEngine,
    event: Lifecycle.Event,
) {
    when (event) {
        Lifecycle.Event.ON_START -> ambientEngine.start()
        Lifecycle.Event.ON_STOP -> ambientEngine.pause()
        else -> Unit
    }
}

/**
 * Temporarily ducks [TerminalAmbientEngine] while this composable is in composition and [ducked]
 * is `true`, restoring full ambient volume as soon as [ducked] becomes `false` or the composable
 * leaves composition (for example, while a forensic lab scan dialog is open).
 */
@Composable
fun TerminalAmbientDuckEffect(
    ducked: Boolean = true,
) {
    if (LocalInspectionMode.current) return

    val koin = getKoin()
    val ambientEngine = remember(koin) {
        koin.getOrNull<TerminalAmbientEngine>() ?: NoOpTerminalAmbientEngine
    }
    TerminalAmbientDuckEffect(
        ambientEngine = ambientEngine,
        ducked = ducked,
    )
}

@Composable
fun TerminalAmbientDuckEffect(
    ambientEngine: TerminalAmbientEngine,
    ducked: Boolean = true,
) {
    DisposableEffect(ambientEngine, ducked) {
        if (ducked) {
            ambientEngine.setDucked(true)
        }
        onDispose {
            if (ducked) {
                ambientEngine.setDucked(false)
            }
        }
    }
}
