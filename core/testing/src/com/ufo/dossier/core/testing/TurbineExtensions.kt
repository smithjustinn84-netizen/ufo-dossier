package com.ufo.dossier.core.testing

import app.cash.turbine.ReceiveTurbine

/** Skips emissions until one matches [predicate]; fails after [maxSteps] items. */
suspend fun <T> ReceiveTurbine<T>.awaitMatching(maxSteps: Int = 8, predicate: (T) -> Boolean): T {
    repeat(maxSteps) {
        val item = awaitItem()
        if (predicate(item)) return item
    }
    error("Expected flow emission matching predicate within $maxSteps items")
}
