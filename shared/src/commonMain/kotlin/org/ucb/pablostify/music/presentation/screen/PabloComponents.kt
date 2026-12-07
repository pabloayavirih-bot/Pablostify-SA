package org.ucb.pablostify.music.presentation.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource as tr
import org.ucb.pablostify.resources.*
import org.ucb.pablostify.music.domain.model.Track
import org.ucb.pablostify.music.presentation.viewmodel.*

/** Shared visual patterns for the Figma based screens. */
internal object PabloUi {
    val screenPadding = 20.dp
    val rowArt = 48.dp
    val albumArt = 138.dp
    val itemSpacing = 14.dp
    val bottomBar: Color @Composable get() = Background
    val miniPlayer: Color @Composable get() = Surface
}

@Composable internal fun PabloHeading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Foreground)
}

@Composable internal fun PabloSection(text: String) {
    PabloHeading(text, Modifier.padding(top = 22.dp, bottom = 12.dp))
}

@Composable internal fun PabloTopBar(title: String, backLabel: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconAction("back", backLabel, onClick = onBack)
        PabloHeading(title, Modifier.weight(1f))
    }
}

@Composable internal fun PabloBrandHeader(title: String, actionIcon: String, actionLabel: String, onAction: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(Res.drawable.pablo_mark), null,
            Modifier.size(32.dp).clip(CircleShape))
        PabloHeading(title, Modifier.weight(1f).padding(start = 12.dp))
        IconAction(actionIcon, actionLabel, onClick = onAction)
    }
}

@Composable internal fun PabloFilterChip(text: String, selected: Boolean = false, onClick: () -> Unit = {}) {
    Text(text, Modifier.clip(CircleShape)
        .border(1.dp, if (selected) Red else Muted.copy(alpha = .55f), CircleShape)
        .background(if (selected) Red else Color.Transparent)
        .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 7.dp),
        fontSize = 12.sp, fontWeight = FontWeight.Medium, color = if(selected) Color.White else Foreground)
}

@Composable internal fun PabloAlbumCard(track: Track, onClick: () -> Unit) {
    Column(Modifier.width(PabloUi.albumArt).clickable(onClick = onClick)) {
        Art(track.cover, Modifier.size(PabloUi.albumArt))
        Text(track.album, maxLines = 2, fontWeight = FontWeight.Bold,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable internal fun PabloCollectionRow(
    title: String, subtitle: String, modifier: Modifier = Modifier,
    artwork: @Composable () -> Unit, onClick: () -> Unit
) {
    Row(modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically) {
        artwork()
        Column(Modifier.weight(1f).padding(start = 13.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Muted, fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 5.dp))
        }
    }
}

@Composable internal fun PabloSongRow(track: Track, active: Boolean, send: (MusicEvent) -> Unit) {
    Row(Modifier.fillMaxWidth().testTag("track_${track.id}").clickable { send(MusicEvent.Play(track)) }
        .padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Art(track.cover, Modifier.size(PabloUi.rowArt))
        Column(Modifier.weight(1f).padding(horizontal = 13.dp)) {
            Text(track.title, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                color = if (active) Red else Foreground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = Muted, fontSize = 12.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 5.dp))
        }
        IconAction("more", tr(Res.string.options)) { send(MusicEvent.Options(track)) }
        IconAction("heart", tr(if (track.favorite) Res.string.remove_favorite else Res.string.add_favorite),
            if (track.favorite) Red else Muted) { send(MusicEvent.Favorite(track.id)) }
    }
}

@Composable internal fun PabloMiniPlayer(track: Track, playing: Boolean, send: (MusicEvent) -> Unit, progress: Float = 0f) {
    Column(Modifier.padding(horizontal = 8.dp).clip(RoundedCornerShape(9.dp))
        .background(PabloUi.miniPlayer).testTag("mini_player")
        .clickable { send(MusicEvent.Expand(true)) }) {
        Row(Modifier.fillMaxWidth().padding(7.dp), verticalAlignment = Alignment.CenterVertically) {
            Art(track.cover, Modifier.size(41.dp))
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(track.title, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, color = Muted, fontSize = 10.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
            }
            IconAction("heart", tr(if (track.favorite) Res.string.remove_favorite else Res.string.add_favorite),
                if (track.favorite) Red else Muted) { send(MusicEvent.Favorite(track.id)) }
            IconAction(if (playing) "pause" else "play", tr(if (playing) Res.string.pause else Res.string.play)) {
                send(MusicEvent.TogglePlay)
            }
        }
        Box(Modifier.padding(horizontal = 8.dp).fillMaxWidth().height(2.dp).background(Color(0xFF66565D))) { Box(Modifier.fillMaxWidth(progress.coerceIn(0f,1f)).height(2.dp).background(Red)) }
    }
}

@Composable internal fun PabloBottomNav(selected: Destination, send: (MusicEvent) -> Unit) {
    Row(Modifier.fillMaxWidth().background(PabloUi.bottomBar).padding(top = 5.dp, bottom = 3.dp),
        horizontalArrangement = Arrangement.SpaceEvenly) {
        listOf(Triple(Destination.HOME, "home", tr(Res.string.home)),
            Triple(Destination.SEARCH, "search", tr(Res.string.search)),
            Triple(Destination.LIBRARY, "library", tr(Res.string.library))).forEach { (dest, icon, label) ->
            val active = selected == dest || (dest == Destination.LIBRARY && selected == Destination.FAVORITES)
            Column(Modifier.weight(1f).testTag("nav_${dest.name}")
                .clickable { send(MusicEvent.Navigate(dest)) }.padding(7.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Glyph(icon, if (active) Foreground else Muted, Modifier.size(23.dp))
                Spacer(Modifier.height(5.dp))
                Text(label, fontSize = 10.sp, color = if (active) Foreground else Muted,
                    fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable internal fun PabloEmptyState(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 35.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(body, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable internal fun PabloPlayButton(enabled: Boolean = true, onClick: () -> Unit) {
    FloatingActionButton(onClick = { if (enabled) onClick() }, containerColor = if (enabled) Red else Surface,
        shape = CircleShape) { Glyph("play") }
}
