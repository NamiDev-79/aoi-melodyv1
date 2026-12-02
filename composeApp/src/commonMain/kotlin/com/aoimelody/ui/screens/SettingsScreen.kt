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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Refresh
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
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.Themes

@Composable
fun SettingsScreen() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val s = ctl.settings
    val level = ctl.levelInfo.level

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(32.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item { PageHeader("Ajustes", "設定 · SETTINGS", "Personaliza AoiMelody a tu estilo") }

        // ── Perfil
        item {
            Section("Perfil", "プロフィール", "👤") {
                var name by remember { mutableStateOf(ctl.profile.name) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Nombre", color = c.text, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(160.dp))
                    AoiTextField(name, {
                        name = it.take(24)
                        ctl.updateProfile { p -> p.copy(name = name) }
                    }, "Tu nombre", Modifier.widthIn(max = 320.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("Mascota compañera", color = c.text, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Pets.all.forEach { p ->
                        val sel = ctl.profile.petId == p.id
                        Column(
                            Modifier.clip(RoundedCornerShape(16.dp))
                                .background(if (sel) c.primary.copy(alpha = 0.18f) else c.text.copy(alpha = 0.04f))
                                .border(if (sel) 2.dp else 1.dp, if (sel) c.primary else c.borderSoft, RoundedCornerShape(16.dp))
                                .clickable { ctl.updateProfile { it.copy(petId = p.id) } }.handCursor()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(p.emoji, fontSize = 28.sp)
                            Text(p.name, fontSize = 11.sp, color = if (sel) c.primary else c.text2, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ── Apariencia
        item {
            Section("Apariencia", "テーマ", "🎨") {
                Text("Tema", color = c.text, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Themes.all.forEach { th ->
                        val locked = level < th.unlockLevel
                        val sel = s.themeId == th.id
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                                .border(if (sel) 2.5.dp else 1.dp, if (sel) th.primary else c.borderSoft, RoundedCornerShape(18.dp))
                                .clickable(enabled = !locked) { ctl.setTheme(th.id) }.handCursor(),
                        ) {
                            Box(
                                Modifier.fillMaxWidth().height(64.dp)
                                    .background(Brush.linearGradient(listOf(th.bg, th.bg2))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(th.primary, th.secondary, th.tertiary).forEach { col ->
                                        Box(Modifier.size(14.dp).clip(CircleShape).background(col))
                                    }
                                }
                                if (locked) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)), contentAlignment = Alignment.Center) {
                                    Text("🔒 Lv ${th.unlockLevel}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column(Modifier.fillMaxWidth().background(c.text.copy(alpha = 0.03f)).padding(8.dp)) {
                                Text("${th.emoji} ${th.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(th.jp, fontSize = 10.sp, color = c.text3, maxLines = 1)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                SettingRow("Color de acento", "Cambia el tono principal del tema") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.width(220.dp).height(10.dp).clip(RoundedCornerShape(50))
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
                        listOf("💿 Vinilo", "🖼️ Portada").forEachIndexed { i, l -> Chip(l, s.nowPlayingStyle == i, { ctl.updateSettings { it.copy(nowPlayingStyle = i) } }) }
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
            Section("Efectos visuales", "エフェクト", "🌸") {
                ToggleRow("Pétalos de sakura", "Lluvia de pétalos animada en el fondo", s.sakura) { v -> ctl.updateSettings { it.copy(sakura = v) } }
                if (s.sakura) {
                    SettingRow("Densidad de pétalos", "${s.petalCount} pétalos") {
                        AoiSlider(((s.petalCount - 6) / 54f).coerceIn(0f, 1f), Modifier.width(240.dp)) { v ->
                            ctl.updateSettings { it.copy(petalCount = (6 + v * 54).toInt()) }
                        }
                    }
                }
                ToggleRow("Fondo animado", "Burbujas de color que flotan lentamente", s.animatedBackground) { v -> ctl.updateSettings { it.copy(animatedBackground = v) } }
                ToggleRow("Portada como fondo", "Usa la carátula difuminada de la canción actual", s.artBackdrop) { v -> ctl.updateSettings { it.copy(artBackdrop = v) } }
                ToggleRow("Visualizador en la barra", "Muestra el mini espectro en la barra de reproducción", s.showVisualizerInBar) { v -> ctl.updateSettings { it.copy(showVisualizerInBar = v) } }
            }
        }

        // ── Reproducción
        item {
            Section("Reproducción", "再生", "🎧") {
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
            Section("Biblioteca", "ライブラリ", "📚") {
                Text("Carpetas vigiladas", color = c.text, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                if (s.folders.isEmpty()) Text("Aún no has añadido carpetas.", fontSize = 13.sp, color = c.text3)
                s.folders.forEach { f ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(c.text.copy(alpha = 0.04f)).padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Folder, null, tint = c.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(f, fontSize = 13.sp, color = c.text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    fontSize = 12.sp, color = c.text3,
                )
            }
        }

        // ── Atajos
        item {
            Section("Atajos de teclado", "ショートカット", "⌨️") {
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
            Section("Datos", "データ", "🗂️") {
                SettingRow("Reiniciar estadísticas", "Borra el historial de escucha (tu nivel y logros se conservan)") {
                    GhostButton("Reiniciar…", { ctl.ui.dialog = DialogState.ResetStats }, small = true, danger = true)
                }
                Text("AoiMelody 青 · v1.0 · Hecho con Kotlin Multiplatform + Compose ♪", fontSize = 11.sp, color = c.text3, modifier = Modifier.alpha(0.8f))
            }
        }
    }
}

@Composable
private fun Section(title: String, jp: String, emoji: String, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalAoi.current
    GlassCard(Modifier.fillMaxWidth(), corner = 24.dp, padding = 22.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Black, color = c.text)
            Spacer(Modifier.width(10.dp))
            Text(jp, fontSize = 12.sp, color = c.secondary, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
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
