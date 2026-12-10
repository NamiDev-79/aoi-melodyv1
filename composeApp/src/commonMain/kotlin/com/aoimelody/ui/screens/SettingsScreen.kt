package com.aoimelody.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.DialogState
import com.aoimelody.core.Pets
import com.aoimelody.ui.components.AoiSwitch
import com.aoimelody.ui.components.AoiTextField
import com.aoimelody.ui.components.Chip
import com.aoimelody.ui.components.GhostButton
import com.aoimelody.ui.components.GlassCard
import com.aoimelody.ui.components.GradientButton
import com.aoimelody.ui.components.IconBtn
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.PageHeader
import com.aoimelody.ui.components.handCursor
import com.aoimelody.ui.components.AoiSlider
import com.aoimelody.ui.components.CustomBackgroundLayer
import com.aoimelody.ui.theme.AoiRadius
import com.aoimelody.ui.theme.AoiSpace
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.LocalAoiFonts
import com.aoimelody.ui.theme.Themes

@Composable
fun SettingsScreen() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val s = ctl.settings
    val level = ctl.levelInfo.level

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(AoiSpace.s6), verticalArrangement = Arrangement.spacedBy(AoiSpace.s4)) {
        item { PageHeader("Ajustes", "設定", "Personaliza AoiMelody a tu estilo") }

        // ── Perfil
        item {
            Section("Perfil", "プロフィール", Icons.Rounded.Person) {
                var name by remember { mutableStateOf(ctl.profile.name) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Nombre", color = c.ink, fontWeight = FontWeight.Bold, modifier = Modifier.width(160.dp))
                    AoiTextField(name, {
                        name = it.take(24)
                        ctl.updateProfile { p -> p.copy(name = name) }
                    }, "Tu nombre", Modifier.widthIn(max = 320.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("Mascota compañera", color = c.ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Pets.all.forEach { p ->
                        val sel = ctl.profile.petId == p.id
                        Column(
                            Modifier.clip(RoundedCornerShape(AoiRadius.lg))
                                .background(if (sel) c.aoi.copy(alpha = 0.14f) else c.surfaceSunken)
                                .border(if (sel) 2.dp else 1.dp, if (sel) c.aoiInk else c.line, RoundedCornerShape(AoiRadius.lg))
                                .clickable { ctl.updateProfile { it.copy(petId = p.id) } }.handCursor()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(p.emoji, fontSize = 26.sp)
                            Text(p.name, fontSize = 11.sp, color = if (sel) c.aoiInk else c.inkMuted, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ── Apariencia
        item {
            Section("Apariencia", "テーマ", Icons.Rounded.Palette) {
                val fonts = LocalAoiFonts.current
                Text("Tema", color = c.ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Themes.all.forEach { th ->
                        val locked = level < th.unlockLevel
                        val sel = s.themeId == th.id
                        val shape = RoundedCornerShape(AoiRadius.lg)
                        Column(
                            Modifier.weight(1f).clip(shape)
                                .border(if (sel) 2.dp else 1.dp, if (sel) th.aoiInk else c.line, shape)
                                .clickable(enabled = !locked) { ctl.setTheme(th.id) }.handCursor(),
                        ) {
                            Box(
                                Modifier.fillMaxWidth().height(56.dp)
                                    .background(th.surfaceBase),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(th.aoi, th.aoiCyan, th.aoiAzure).forEach { col ->
                                        Box(Modifier.size(12.dp).clip(CircleShape).background(col))
                                    }
                                }
                                if (locked) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.58f)), contentAlignment = Alignment.Center) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                        Text("Nv ${th.unlockLevel}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Column(Modifier.fillMaxWidth().background(c.surfaceSunken).padding(8.dp)) {
                                Text(th.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(th.jp, fontFamily = fonts.jp, fontSize = 10.sp, color = c.inkMuted, maxLines = 1)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                SettingRow("Color de acento", "Cambia el tono principal del tema") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.width(220.dp).height(10.dp).clip(CircleShape)
                                .background(Brush.horizontalGradient((0..6).map { Color.hsv(it * 60f % 360f, 0.7f, 1f) })),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AoiSlider(
                        if (s.accentHue < 0f) 0f else s.accentHue / 360f, Modifier.weight(1f), live = true,
                    ) { v -> ctl.updateSettings { it.copy(accentHue = v * 359f) } }
                    Spacer(Modifier.width(12.dp))
                    GhostButton("Por defecto", { ctl.updateSettings { it.copy(accentHue = -1f) } }, small = true)
                }
                Spacer(Modifier.height(10.dp))
                SettingRow("Escala de la interfaz", "Tamaño de textos y controles: ${(s.uiScale * 100).toInt()}%") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.85f, 0.9f, 1f, 1.1f, 1.2f).forEach { v ->
                            Chip("${(v * 100).toInt()}%", kotlin.math.abs(s.uiScale - v) < 0.01f, { ctl.updateSettings { it.copy(uiScale = v) } })
                        }
                    }
                }
                SettingRow("Pantalla «Reproduciendo»", "Estilo de la portada a pantalla completa") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Vinilo", "Portada").forEachIndexed { i, l -> Chip(l, s.nowPlayingStyle == i, { ctl.updateSettings { it.copy(nowPlayingStyle = i) } }) }
                    }
                }
                SettingRow("Visualizador", "Estilo del espectro de audio") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Barras", "Espejo", "Circular", "Onda").forEachIndexed { i, l -> Chip(l, s.visualizerStyle == i, { ctl.updateSettings { it.copy(visualizerStyle = i) } }) }
                    }
                }
            }
        }

        // ── Efectos
        item {
            Section("Efectos visuales", "エフェクト", Icons.Rounded.AutoAwesome) {
                ToggleRow("Pétalos de sakura", "Lluvia de pétalos animada en el fondo", s.sakura) { v -> ctl.updateSettings { it.copy(sakura = v) } }
                if (s.sakura) {
                    SettingRow("Densidad de pétalos", "${s.petalCount} pétalos") {
                        AoiSlider(((s.petalCount - 6) / 54f).coerceIn(0f, 1f), Modifier.width(240.dp)) { v ->
                            ctl.updateSettings { it.copy(petalCount = (6 + v * 54).toInt()) }
                        }
                    }
                }
                ToggleRow("Fondo animado", "Burbujas de color que flotan lentamente", s.animatedBackground) { v -> ctl.updateSettings { it.copy(animatedBackground = v) } }
                ToggleRow("Portada como fondo", "Usa la carátula difuminada de la canción actual (si no hay imagen propia)", s.artBackdrop) { v -> ctl.updateSettings { it.copy(artBackdrop = v) } }
                ToggleRow("Visualizador en la barra", "Muestra el mini espectro en la barra de reproducción", s.showVisualizerInBar) { v -> ctl.updateSettings { it.copy(showVisualizerInBar = v) } }

                Spacer(Modifier.height(14.dp))
                SettingRow("Imagen de fondo propia", if (s.customBgPath.isBlank()) "Ninguna seleccionada" else s.customBgPath.substringAfterLast('\\').substringAfterLast('/')) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (s.customBgPath.isNotBlank()) {
                            GhostButton("Quitar", { ctl.updateSettings { it.copy(customBgPath = "") } }, icon = Icons.Rounded.Close, small = true)
                        }
                        GradientButton("Elegir imagen…", {
                            ctl.platform.pickImageFile()?.let { path ->
                                ctl.updateSettings { it.copy(customBgPath = path) }
                            }
                        }, icon = Icons.Rounded.Image, small = true)
                    }
                }
                if (s.customBgPath.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    val previewShape = RoundedCornerShape(AoiRadius.lg)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.width(180.dp).height(104.dp).clip(previewShape)
                                .background(c.surfaceBase)
                                .border(1.dp, c.line, previewShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            CustomBackgroundLayer(
                                s.customBgPath,
                                s.customBgOpacity,
                                s.customBgBlur * 0.4f,
                                s.customBgDim,
                                s.customBgTint,
                                s.customBgScale,
                                maxSizePx = 360,
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Vista previa", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.ink)
                                Text("Contraste del texto", fontSize = 10.sp, color = c.inkMuted)
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SettingRow("Opacidad", "${(s.customBgOpacity * 100).toInt()}%") {
                                AoiSlider(((s.customBgOpacity - 0.05f) / 0.95f).coerceIn(0f, 1f), Modifier.width(200.dp)) { v ->
                                    ctl.updateSettings { it.copy(customBgOpacity = 0.05f + v * 0.95f) }
                                }
                            }
                            SettingRow("Desenfoque", "${s.customBgBlur.toInt()} dp") {
                                AoiSlider((s.customBgBlur / 80f).coerceIn(0f, 1f), Modifier.width(200.dp)) { v ->
                                    ctl.updateSettings { it.copy(customBgBlur = v * 80f) }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    SettingRow("Velo del tema", "${(s.customBgDim * 100).toInt()}% · mantiene la legibilidad del texto") {
                        AoiSlider((s.customBgDim / 0.85f).coerceIn(0f, 1f), Modifier.width(200.dp)) { v ->
                            ctl.updateSettings { it.copy(customBgDim = v * 0.85f) }
                        }
                    }
                    SettingRow("Tinte del tema", "${(s.customBgTint * 100).toInt()}% · armoniza los colores con tu tema") {
                        AoiSlider((s.customBgTint / 0.70f).coerceIn(0f, 1f), Modifier.width(200.dp)) { v ->
                            ctl.updateSettings { it.copy(customBgTint = v * 0.70f) }
                        }
                    }
                    SettingRow("Ajuste de imagen", "Cómo se adapta la imagen a la ventana") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Rellenar", "Ajustar").forEachIndexed { i, l ->
                                Chip(l, s.customBgScale == i, { ctl.updateSettings { it.copy(customBgScale = i) } })
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.End) {
                        GhostButton("Restablecer propiedades", {
                            ctl.updateSettings {
                                it.copy(
                                    customBgOpacity = 0.35f,
                                    customBgBlur = 18f,
                                    customBgDim = 0.40f,
                                    customBgTint = 0.15f,
                                    customBgScale = 0,
                                )
                            }
                        }, small = true)
                    }
                }
            }
        }

        // ── Reproducción
        item {
            Section("Reproducción", "再生", Icons.Rounded.Headphones) {
                SettingRow("Ecualizador de 10 bandas", if (s.eqEnabled) "Activado · ${s.eqPreset}" else "Desactivado") {
                    GradientButton("Abrir ecualizador", { ctl.ui.eqOpen = true }, icon = Icons.Rounded.Equalizer, small = true)
                }
                SettingRow("Temporizador de apagado", ctl.sleepAt?.let { "Activo" } ?: if (ctl.sleepAfterTrack) "Al terminar la canción" else "Desactivado") {
                    GhostButton("Configurar…", { ctl.ui.dialog = DialogState.SleepTimer }, small = true)
                }
                ToggleRow("Cerrar a la bandeja", "Al cerrar la ventana, la música sigue sonando en la bandeja del sistema", s.closeToTray) { v -> ctl.updateSettings { it.copy(closeToTray = v) } }
                ToggleRow("Notificaciones", "Avisos al cambiar de canción y otras novedades", s.notifications) { v -> ctl.updateSettings { it.copy(notifications = v) } }
            }
        }

        // ── Biblioteca
        item {
            Section("Biblioteca", "ライブラリ", Icons.Rounded.LibraryMusic) {
                Text("Carpetas vigiladas", color = c.ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (s.folders.isEmpty()) Text("Aún no has añadido carpetas.", fontSize = 13.sp, color = c.inkMuted)
                s.folders.forEach { f ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(AoiRadius.md)).background(c.surfaceSunken).padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Folder, null, tint = c.aoiInk, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(f, fontSize = 13.sp, color = c.ink, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        IconBtn(Icons.Rounded.Close, { ctl.removeFolder(f) }, size = 28.dp, iconSize = 16.dp, description = "Quitar")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GradientButton("Añadir carpeta", { ctl.addFolder() }, icon = Icons.Rounded.CreateNewFolder, small = true)
                    GhostButton(if (ctl.scanning) "Escaneando…" else "Re-escanear", { ctl.rescan() }, icon = Icons.Rounded.Refresh, small = true)
                    GhostButton("Abrir archivos…", { ctl.addFilesDialog() }, icon = Icons.Rounded.LibraryMusic, small = true)
                    GhostButton("Importar M3U", { ctl.importPlaylist() }, icon = Icons.Rounded.FileDownload, small = true)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "${ctl.tracks.size} canciones · Formatos: ${ctl.platform.supportedExtensions.joinToString(", ") { it.uppercase() }}",
                    fontSize = 12.sp, color = c.inkMuted,
                )
            }
        }

        // ── Atajos
        item {
            Section("Atajos de teclado", "ショートカット", Icons.Rounded.Keyboard) {
                val keys = listOf(
                    "Espacio" to "Reproducir / pausar",
                    "← / →" to "Retroceder / avanzar 5 s",
                    "Ctrl + ← / →" to "Canción anterior / siguiente",
                    "Ctrl + ↑ / ↓" to "Subir / bajar volumen",
                    "Ctrl + M" to "Silenciar",
                    "Ctrl + S" to "Aleatorio",
                    "Ctrl + R" to "Modo repetición",
                    "Ctrl + F" to "Buscar",
                    "Ctrl + L" to "Letra",
                    "Ctrl + Q" to "Cola",
                    "Ctrl + E" to "Ecualizador",
                    "Ctrl + D" to "Favorito",
                    "Ctrl + O" to "Abrir archivos",
                    "Ctrl + Shift + N" to "Nueva playlist",
                    "F11" to "Pantalla «Reproduciendo»",
                    "Esc" to "Cerrar / volver",
                )
                keys.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        pair.forEach { (k, d) ->
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.clip(RoundedCornerShape(8.dp)).background(c.text.copy(alpha = 0.07f))
                                        .border(1.dp, c.border, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
                                ) { Text(k, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.text) }
                                Spacer(Modifier.width(10.dp))
                                Text(d, fontSize = 13.sp, color = c.text2)
                            }
                        }
                    }
                }
            }
        }

        // ── Datos
        item {
            Section("Datos", "データ", Icons.Rounded.Storage) {
                SettingRow("Reiniciar estadísticas", "Borra el historial de escucha (tu nivel y logros se conservan)") {
                    GhostButton("Reiniciar…", { ctl.ui.dialog = DialogState.ResetStats }, small = true, danger = true)
                }
                Text("AoiMelody 青 · v1.0 · Hecho con Kotlin Multiplatform y Compose", fontSize = 11.sp, color = c.inkMuted)
            }
        }
    }
}

@Composable
private fun Section(title: String, jp: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    GlassCard(Modifier.fillMaxWidth(), corner = AoiRadius.lg, padding = AoiSpace.s5) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = c.aoiInk, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink)
            Spacer(Modifier.width(10.dp))
            Text(jp, fontFamily = fonts.jp, fontSize = 12.sp, color = c.aoiInk, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(AoiSpace.s4))
        content()
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String?, trailing: @Composable () -> Unit) {
    val c = LocalAoi.current
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            if (subtitle != null) Text(subtitle, color = c.text3, fontSize = 12.sp)
        }
        Spacer(Modifier.width(16.dp))
        trailing()
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    SettingRow(title, subtitle) { AoiSwitch(checked, onChange) }
}
