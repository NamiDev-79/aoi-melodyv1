package com.aoimelody

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.awtTransferable
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Notification
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberTrayState
import androidx.compose.ui.window.rememberWindowState
import com.aoimelody.core.AppController
import com.aoimelody.core.WindowChrome
import com.aoimelody.platform.DesktopPlatform
import com.aoimelody.ui.App
import com.aoimelody.ui.MiniPlayer
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.painter.BitmapPainter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.awt.Cursor
import java.awt.GraphicsEnvironment
import java.awt.datatransfer.DataFlavor
import java.io.File
import java.util.logging.Level
import java.util.logging.Logger
import javax.swing.UIManager

// Referencia fuerte: si el logger se recolecta, vuelve a su nivel por defecto.
private val tagLogger: Logger = Logger.getLogger("org.jaudiotagger")

@OptIn(ExperimentalComposeUiApi::class)
fun main(args: Array<String>) {
    runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }
    tagLogger.level = Level.OFF

    val platform = DesktopPlatform()
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    val ctl = AppController(platform, scope)
    if (args.isNotEmpty()) ctl.openPaths(args.toList(), play = true)

    application {
        val icon = remember { BitmapPainter(platform.appIcon, filterQuality = FilterQuality.High) }
        var trayHidden by remember { mutableStateOf(false) }
        val quit = {
            ctl.shutdown()
            exitApplication()
        }

        val trayState = rememberTrayState()
        LaunchedEffect(Unit) {
            // Aviso del sistema solo si la app no está a la vista (bandeja o mini reproductor).
            ctl.systemNotifier = { title, message ->
                if (ctl.miniMode || trayHidden) trayState.sendNotification(Notification(title, message))
            }
        }

        Tray(
            state = trayState,
            icon = icon,
            tooltip = "AoiMelody 青" + (ctl.current?.let { " — ${it.title}" } ?: ""),
            onAction = { trayHidden = false; ctl.miniMode = false },
        ) {
            Item(if (ctl.isPlaying) "⏸ Pausar" else "▶ Reproducir", onClick = { ctl.togglePlay() })
            Item("⏭ Siguiente", onClick = { ctl.next() })
            Item("⏮ Anterior", onClick = { ctl.previous() })
            Separator()
            Item("Mini reproductor", onClick = { trayHidden = false; ctl.miniMode = true; ctl.noteMiniUsed() })
            Item("Mostrar AoiMelody", onClick = { trayHidden = false; ctl.miniMode = false })
            Separator()
            Item("Salir", onClick = quit)
        }

        // ───────────── Ventana principal ─────────────
        val state = rememberWindowState(size = DpSize(1360.dp, 860.dp), position = WindowPosition(Alignment.Center))
        Window(
            onCloseRequest = { if (ctl.settings.closeToTray) trayHidden = true else quit() },
            state = state,
            visible = !ctl.miniMode && !trayHidden,
            title = "AoiMelody 青",
            icon = icon,
            undecorated = true,
            onKeyEvent = { ctl.handleKey(it) },
        ) {
            LaunchedEffect(Unit) {
                window.minimumSize = java.awt.Dimension(1000, 680)
                window.maximizedBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds
            }
            val chrome = remember {
                WindowChrome(
                    dragArea = { m, content -> WindowDraggableArea(m) { content() } },
                    minimize = { state.isMinimized = true },
                    toggleMaximize = {
                        state.placement = if (state.placement == WindowPlacement.Maximized) WindowPlacement.Floating else WindowPlacement.Maximized
                    },
                    close = { if (ctl.settings.closeToTray) trayHidden = true else quit() },
                    isMaximized = { state.placement == WindowPlacement.Maximized },
                )
            }
            val dropTarget = remember {
                object : DragAndDropTarget {
                    override fun onEntered(event: DragAndDropEvent) { ctl.dragHover = true }
                    override fun onExited(event: DragAndDropEvent) { ctl.dragHover = false }
                    override fun onEnded(event: DragAndDropEvent) { ctl.dragHover = false }
                    override fun onDrop(event: DragAndDropEvent): Boolean {
                        ctl.dragHover = false
                        val files = runCatching {
                            @Suppress("UNCHECKED_CAST")
                            (event.awtTransferable.getTransferData(DataFlavor.javaFileListFlavor) as List<File>).map { it.absolutePath }
                        }.getOrNull().orEmpty()
                        if (files.isEmpty()) return false
                        ctl.openPaths(files, play = true)
                        return true
                    }
                }
            }
            Box(Modifier.fillMaxSize().dragAndDropTarget(shouldStartDragAndDrop = { true }, target = dropTarget)) {
                App(ctl, chrome)
                if (state.placement != WindowPlacement.Maximized) {
                    // Bordes de redimensionado (ventana sin decoración)
                    fun Modifier.resizer(dx: Boolean, dy: Boolean) = pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val s = state.size
                            val w = if (dx) (s.width + drag.x.toDp()).coerceAtLeast(1000.dp) else s.width
                            val h = if (dy) (s.height + drag.y.toDp()).coerceAtLeast(680.dp) else s.height
                            state.size = DpSize(w, h)
                        }
                    }
                    Box(
                        Modifier.align(Alignment.CenterEnd).width(6.dp).fillMaxHeight()
                            .pointerHoverIcon(PointerIcon(Cursor(Cursor.E_RESIZE_CURSOR))).resizer(dx = true, dy = false),
                    )
                    Box(
                        Modifier.align(Alignment.BottomCenter).height(6.dp).fillMaxWidth()
                            .pointerHoverIcon(PointerIcon(Cursor(Cursor.S_RESIZE_CURSOR))).resizer(dx = false, dy = true),
                    )
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(14.dp)
                            .pointerHoverIcon(PointerIcon(Cursor(Cursor.SE_RESIZE_CURSOR))).resizer(dx = true, dy = true),
                    )
                }
            }
        }

        // ───────────── Mini reproductor ─────────────
        if (ctl.miniMode && !trayHidden) {
            val miniState = rememberWindowState(size = DpSize(400.dp, 128.dp), position = WindowPosition(Alignment.BottomEnd))
            Window(
                onCloseRequest = { ctl.miniMode = false },
                state = miniState,
                title = "AoiMelody mini",
                icon = icon,
                undecorated = true,
                transparent = true,
                alwaysOnTop = true,
                resizable = false,
                onKeyEvent = { ctl.handleKey(it) },
            ) {
                MiniPlayer(
                    ctl,
                    dragArea = { m, content -> WindowDraggableArea(m) { content() } },
                    onExpand = { ctl.miniMode = false },
                    onClose = { ctl.miniMode = false },
                )
            }
        }
    }
}
