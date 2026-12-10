package com.aoimelody.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.AppController
import com.aoimelody.core.LocalPlatform
import com.aoimelody.core.RightPanel
import com.aoimelody.core.Screen
import com.aoimelody.core.WindowChrome
import com.aoimelody.ui.components.AoiIsotipo
import com.aoimelody.ui.components.AppBackground
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.theme.AoiRadius
import com.aoimelody.ui.theme.AoiSpace
import com.aoimelody.ui.screens.AchievementsScreen
import com.aoimelody.ui.screens.AlbumDetailScreen
import com.aoimelody.ui.screens.AlbumsScreen
import com.aoimelody.ui.screens.ArtistDetailScreen
import com.aoimelody.ui.screens.ArtistsScreen
import com.aoimelody.ui.screens.DownloadsScreen
import com.aoimelody.ui.screens.FolderDetailScreen
import com.aoimelody.ui.screens.FoldersScreen
import com.aoimelody.ui.screens.GenreDetailScreen
import com.aoimelody.ui.screens.GenresScreen
import com.aoimelody.ui.screens.HomeScreen
import com.aoimelody.ui.screens.PlaylistDetailScreen
import com.aoimelody.ui.screens.PlaylistsScreen
import com.aoimelody.ui.screens.SearchScreen
import com.aoimelody.ui.screens.SettingsScreen
import com.aoimelody.ui.screens.SmartDetailScreen
import com.aoimelody.ui.screens.SongsScreen
import com.aoimelody.ui.screens.StatsScreen
import com.aoimelody.ui.theme.AoiMelodyTheme
import com.aoimelody.ui.theme.AoiTheme
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.Themes

fun AppController.activeTheme(): AoiTheme {
    val level = levelInfo.level
    val base = Themes.byId(settings.themeId).let { if (it.unlockLevel > level) Themes.aoi else it }
    return base.withAccentHue(settings.accentHue)
}

/** Proveedores comunes (controlador, plataforma, tema y escala de UI). */
@Composable
fun AoiProviders(ctl: AppController, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalController provides ctl,
        LocalPlatform provides ctl.platform,
        LocalDensity provides Density(density.density * ctl.settings.uiScale, density.fontScale),
    ) {
        AoiMelodyTheme(ctl.activeTheme(), ctl.platform.fonts) { content() }
    }
}

@Composable
fun App(ctl: AppController, chrome: WindowChrome) {
    AoiProviders(ctl) {
        val s = ctl.settings
        Box(Modifier.fillMaxSize()) {
            AppBackground(
                ctl.current?.artPath,
                s.artBackdrop,
                s.animatedBackground,
                s.sakura,
                s.petalCount,
                s.customBgPath,
                s.customBgOpacity,
                s.customBgBlur,
                s.customBgDim,
                s.customBgTint,
                s.customBgScale,
            )
            Column(Modifier.fillMaxSize()) {
                TitleBar(chrome)
                Row(Modifier.weight(1f)) {
                    Sidebar(Modifier.width(250.dp).fillMaxHeight())
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        ScreenHost()
                        FloatingRightPanel(Modifier.align(Alignment.TopEnd))
                    }
                }
                PlayerBar()
            }
            AnimatedVisibility(
                ctl.ui.nowPlayingOpen,
                enter = slideInVertically(tween(380)) { it } + fadeIn(),
                exit = slideOutVertically(tween(300)) { it } + fadeOut(),
            ) {
                NowPlayingScreen(chrome)
            }
            if (ctl.ui.eqOpen) EqualizerDialog()
            DialogHost()
            ToastHost(Modifier.align(Alignment.TopEnd).padding(top = 64.dp, end = 20.dp))
            if (ctl.dragHover) DropOverlay()
            if (!s.onboarded) Onboarding()
        }
    }
}

/** Panel de Cola/Letra flotante: se superpone al contenido sin empujarlo. */
@Composable
private fun FloatingRightPanel(modifier: Modifier) {
    val ctl = LocalController.current
    AnimatedVisibility(
        ctl.ui.rightPanel != RightPanel.None,
        modifier = modifier,
        enter = slideInHorizontally { it } + fadeIn(),
        exit = slideOutHorizontally { it } + fadeOut(),
    ) {
        RightPanelHost(Modifier.width(380.dp).fillMaxHeight())
    }
}

@Composable
private fun ScreenHost() {
    val ctl = LocalController.current
    Crossfade(ctl.ui.screen, animationSpec = tween(220)) { screen ->
        when (screen) {
            Screen.Home -> HomeScreen()
            Screen.Songs -> SongsScreen()
            Screen.Albums -> AlbumsScreen()
            is Screen.AlbumDetail -> AlbumDetailScreen(screen.key)
            Screen.Artists -> ArtistsScreen()
            is Screen.ArtistDetail -> ArtistDetailScreen(screen.name)
            Screen.Genres -> GenresScreen()
            is Screen.GenreDetail -> GenreDetailScreen(screen.name)
            Screen.Folders -> FoldersScreen()
            is Screen.FolderDetail -> FolderDetailScreen(screen.path)
            Screen.Downloads -> DownloadsScreen()
            Screen.Playlists -> PlaylistsScreen()
            is Screen.PlaylistDetail -> PlaylistDetailScreen(screen.id)
            is Screen.SmartDetail -> SmartDetailScreen(screen.list)
            Screen.Stats -> StatsScreen()
            Screen.Achievements -> AchievementsScreen()
            Screen.Settings -> SettingsScreen()
            Screen.Search -> SearchScreen()
        }
    }
}

@Composable
private fun DropOverlay() {
    val c = LocalAoi.current
    Box(
        Modifier.fillMaxSize().background(c.surfaceBase.copy(alpha = 0.86f)).padding(AoiSpace.s8)
            .border(2.dp, c.aoiInk, RoundedCornerShape(AoiRadius.lg)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AoiIsotipo(Modifier.size(72.dp))
            Text("Suelta tu música aquí", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.ink, modifier = Modifier.padding(top = AoiSpace.s4))
            Text("Archivos para reproducir · carpetas para añadir a la biblioteca", fontSize = 14.sp, color = c.inkMuted)
        }
    }
}
