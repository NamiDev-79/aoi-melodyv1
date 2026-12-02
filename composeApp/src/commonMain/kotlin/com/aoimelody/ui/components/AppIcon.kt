package com.aoimelody.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import com.aoimelody.core.LocalPlatform

/** Icono de la app (auriculares con 青), cargado desde los recursos de la plataforma. */
@Composable
fun rememberAppIcon(): Painter {
    val platform = LocalPlatform.current
    return remember(platform) { BitmapPainter(platform.appIcon, filterQuality = FilterQuality.High) }
}
