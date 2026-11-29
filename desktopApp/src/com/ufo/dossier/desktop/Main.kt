package com.ufo.dossier.desktop

import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.ufo.dossier.app.FieldTerminalApp
import com.ufo.dossier.core.logging.TerminalLogger
import com.ufo.dossier.di.initKoin
import org.jetbrains.skia.Image
import org.koin.core.context.stopKoin
import java.awt.Desktop
import java.awt.Dimension
import java.awt.desktop.QuitStrategy
import kotlin.system.exitProcess

private val DefaultWindowSize = DpSize(1280.dp, 800.dp)
private const val MIN_WINDOW_WIDTH_PX = 800
private const val MIN_WINDOW_HEIGHT_PX = 600

fun main() {
    // macOS Cmd+Q would otherwise System.exit() straight away and skip the shutdown below.
    // Closing every window instead routes it through onCloseRequest like the close button.
    if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.APP_QUIT_STRATEGY)) {
        Desktop.getDesktop().setQuitStrategy(QuitStrategy.CLOSE_ALL_WINDOWS)
    }
    initKoin()
    TerminalLogger.i("UFO Dossier desktop initialized with Koin DI")

    // exitProcessOnExit = false: Koin is closed only after the window and all composition are gone,
    // so no ViewModel can touch the database or audio engines after they're released.
    application(exitProcessOnExit = false) {
        val windowState = rememberWindowState(size = DefaultWindowSize)
        Window(
            onCloseRequest = ::exitApplication,
            title = "UFO Dossier",
            state = windowState,
            icon = launcherIcon,
        ) {
            window.minimumSize = Dimension(MIN_WINDOW_WIDTH_PX, MIN_WINDOW_HEIGHT_PX)
            FieldTerminalApp()
        }
    }
    // Closes Koin singletons: the audio mixer and engine threads stop and the database closes.
    stopKoin()
    TerminalLogger.i("UFO Dossier desktop shut down cleanly")
    exitProcess(0)
}

private val launcherIcon by lazy {
    val stream = requireNotNull(Thread.currentThread().contextClassLoader.getResourceAsStream("app_icon.png"))
    BitmapPainter(Image.makeFromEncoded(stream.use { it.readBytes() }).toComposeImageBitmap())
}
