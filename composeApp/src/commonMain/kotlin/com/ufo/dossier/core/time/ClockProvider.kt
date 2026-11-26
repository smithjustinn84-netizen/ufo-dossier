package com.ufo.dossier.core.time

fun interface ClockProvider {
    fun nowMillis(): Long
}

object SystemClockProvider : ClockProvider {
    override fun nowMillis(): Long = platformCurrentTimeMillis()
}

internal expect fun platformCurrentTimeMillis(): Long
