package com.ufo.dossier.core.ui

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

/*
 * Explicit savers for collection-valued UI state, so progress survives rotation, folding and
 * window resizes without relying on the platform accepting Kotlin collections as-is.
 */

internal val IntListSaver: Saver<List<Int>, Any> = listSaver(
    save = { it.toList() },
    restore = { it.toList() },
)

internal val FloatListSaver: Saver<List<Float>, Any> = listSaver(
    save = { it.toList() },
    restore = { it.toList() },
)

internal val IntSetSaver: Saver<Set<Int>, Any> = listSaver(
    save = { it.toList() },
    restore = { it.toSet() },
)
