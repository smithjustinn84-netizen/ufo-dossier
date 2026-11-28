package com.ufo.dossier.core.logging

import co.touchlab.kermit.Logger

object TerminalLogger {
    private const val TAG = "UfoTerminal"
    private val logger = Logger.withTag(TAG)

    fun d(message: String, throwable: Throwable? = null) {
        logger.d(throwable = throwable, tag = TAG) { message }
    }

    fun d(throwable: Throwable? = null, message: () -> String) {
        logger.d(throwable = throwable, tag = TAG, message = message)
    }

    fun i(message: String, throwable: Throwable? = null) {
        logger.i(throwable = throwable, tag = TAG) { message }
    }

    fun i(throwable: Throwable? = null, message: () -> String) {
        logger.i(throwable = throwable, tag = TAG, message = message)
    }

    fun w(message: String, throwable: Throwable? = null) {
        logger.w(throwable = throwable, tag = TAG) { message }
    }

    fun w(throwable: Throwable? = null, message: () -> String) {
        logger.w(throwable = throwable, tag = TAG, message = message)
    }

    fun e(message: String, throwable: Throwable? = null) {
        logger.e(throwable = throwable, tag = TAG) { message }
    }

    fun e(throwable: Throwable? = null, message: () -> String) {
        logger.e(throwable = throwable, tag = TAG, message = message)
    }
}
