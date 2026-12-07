package org.ucb.pablostify.music.presentation.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource as tr
import org.ucb.pablostify.resources.*
import org.ucb.pablostify.music.domain.model.Track
import org.ucb.pablostify.music.domain.usecase.FilterTracksUseCase
import org.ucb.pablostify.music.presentation.viewmodel.*

@Composable
fun MusicScreen(s: MusicState, send: (MusicEvent) -> Unit, requestNotifications: () -> Unit, changeLanguage: (String) -> Unit, importMusic: () -> Unit = {}, importing: Boolean = false) {
    val snackbar=remember { SnackbarHostState() }
    val message=when(s.message) { "offline" -> tr(Res.string.offline); "audio_error" -> tr(Res.string.audio_error); "operation_error" -> tr(Res.string.operation_error); "saved" -> tr(Res.string.saved); "import_required" -> tr(Res.string.import_required); "reset_sent" -> tr(Res.string.reset_sent); "backup_saved" -> tr(Res.string.backup_saved); "backup_restored" -> tr(Res.string.backup_restored); else -> s.message }
    LaunchedEffect(message) { if(message!=null) { snackbar.showSnackbar(message); send(MusicEvent.DismissMessage) } }
    s.optionsTrack?.let { TrackOptions(it,s,send) }
    Box(Modifier.fillMaxSize().background(Background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        if(s.playerExpanded && s.current!=null) {
            Player(s,send)
            SnackbarHost(snackbar,Modifier.align(Alignment.BottomCenter))
        }
        else Scaffold(containerColor=Background, snackbarHost={ SnackbarHost(snackbar) }, bottomBar={
            Column {
                s.current?.let { PabloMiniPlayer(it,s.playing,send,s.progress) }
                PabloBottomNav(s.destination,send)
            }
        }) { padding ->
            Box(Modifier.padding(padding)) {
                when(s.destination) {
                    Destination.HOME -> Home(s,send)
                    Destination.SEARCH -> Search(s,send)
                    Destination.LIBRARY -> Library(s,send,importMusic,importing)
                    Destination.FAVORITES -> Favorites(s,send)
                    Destination.SETTINGS -> Settings(s,send,requestNotifications,changeLanguage)
                    Destination.COLLECTION, Destination.PLAYLIST -> CollectionScreen(s,send)
                    Destination.PLAYLISTS -> PlaylistsScreen(s,send)
                    Destination.QUEUE -> QueueScreen(s,send)
                    Destination.ACCOUNT -> AccountScreen(s,send)
                }
            }
        }
    }
}
@Composable private fun Home(s: MusicState, send: (MusicEvent)->Unit) {
    val recent=s.library.recentIds.mapNotNull { id -> s.tracks.find { it.id==id } }
    val featured=recent.firstOrNull() ?: s.tracks.firstOrNull()
    LazyColumn(Modifier.fillMaxSize().background(BrandGradient),contentPadding=PaddingValues(20.dp)) {
        item {
            PabloBrandHeader("PabloStify","settings",tr(Res.string.settings)) {
                send(MusicEvent.Navigate(Destination.SETTINGS))
            }
            Text(tr(Res.string.greeting), fontSize=20.sp, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=12.dp,bottom=14.dp))
            val album=s.tracks.firstOrNull()
            val shortcuts=listOf(tr(Res.string.liked),tr(Res.string.playlists),album?.album ?: tr(Res.string.albums),tr(Res.string.recent))
            shortcuts.chunked(2).forEachIndexed { row, pair ->
                Row(Modifier.fillMaxWidth().padding(bottom=8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    pair.forEachIndexed { col,label ->
                        val index=row*2+col
                        Row(Modifier.weight(1f).height(58.dp).clip(RoundedCornerShape(5.dp)).background(Surface).clickable {
                            when(index) { 0 -> send(MusicEvent.Navigate(Destination.FAVORITES)); 1 -> send(MusicEvent.Navigate(Destination.PLAYLISTS)); 2 -> album?.let { send(MusicEvent.OpenAlbum(it.album)) }; else -> featured?.let { send(MusicEvent.Play(it)) } }
                        },verticalAlignment=Alignment.CenterVertically) {
                            if(index==0) HeartTile(Modifier.size(58.dp)) else Art((if(index==3) recent.firstOrNull() else album)?.cover ?: "un_verano_sin_ti",Modifier.size(58.dp))
                            Text(label,Modifier.padding(start=8.dp,end=4.dp),fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            album?.let { t ->
                val albumTracks=s.tracks.filter { it.album==t.album }
                PabloSection(tr(Res.string.albums))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Surface).clickable { send(MusicEvent.OpenAlbum(t.album)) }.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                    Art(t.cover,Modifier.size(104.dp))
                    Column(Modifier.weight(1f).padding(start=14.dp)) {
                        Text(t.album,fontSize=19.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis)
                        Text(t.artist,color=Muted,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.padding(top=6.dp))
                        Row(Modifier.fillMaxWidth().padding(top=8.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("${albumTracks.size} ${tr(Res.string.songs)}",Modifier.weight(1f),color=Muted,fontSize=11.sp)
                            PabloPlayButton(enabled=albumTracks.isNotEmpty()) { send(MusicEvent.PlayCollection(albumTracks)) }
                        }
                    }
                }
            }
            PabloSection(tr(Res.string.music))
            LazyRow(horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                items(s.tracks,key={it.id}) { t ->
                    Column(Modifier.width(132.dp).clickable { send(MusicEvent.Play(t)); send(MusicEvent.Expand(true)) }) {
                        Art(t.cover,Modifier.size(132.dp))
                        Text(t.title,fontWeight=FontWeight.SemiBold,fontSize=13.sp,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.padding(top=8.dp))
                        Text(t.artist,color=Muted,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.padding(top=3.dp))
                    }
                }
            }
            if(s.tracks.distinctBy { it.album }.size>1) {
                PabloSection(tr(Res.string.albums))
                AlbumShelf(s,send)
            }
        }
        if(s.config.recommendations) item {
            PabloSection(tr(Res.string.discover))
            val favorites=s.tracks.filter { it.favorite }
            val mix=if(favorites.isNotEmpty()) favorites else s.tracks
            if(mix.isNotEmpty()) {
                Text(tr(Res.string.made_for),color=Muted)
                Row(Modifier.fillMaxWidth().padding(top=12.dp).clip(RoundedCornerShape(8.dp)).background(Surface).clickable { send(MusicEvent.PlayCollection(mix)) },verticalAlignment=Alignment.CenterVertically) {
                    Art(mix.first().cover,Modifier.size(88.dp))
                    Column(Modifier.weight(1f).padding(12.dp)) { Text(tr(Res.string.daily_mix),fontWeight=FontWeight.Bold); Text("${mix.size} ${tr(Res.string.songs)}",color=Muted,fontSize=12.sp) }
                    Glyph("play",Red,Modifier.size(24.dp))
                }
            }
        }
        item { PabloSection(tr(Res.string.recent)); if(recent.isEmpty()) Text(tr(Res.string.empty_recent),color=Muted) }
        items(recent.take(10),key={it.id}) { PabloSongRow(it,s.current?.id==it.id,send) }
    }
}
@Composable private fun Search(s: MusicState,send:(MusicEvent)->Unit) {
    val filtered=FilterTracksUseCase()(s.tracks,s.query)
    LazyColumn(contentPadding=PaddingValues(20.dp),modifier=Modifier.fillMaxSize().background(BrandGradient)) {
        item {
            PabloBrandHeader(tr(Res.string.search),"settings",tr(Res.string.settings)) { send(MusicEvent.Navigate(Destination.SETTINGS)) }; Spacer(Modifier.height(20.dp))
            OutlinedTextField(value=s.query,onValueChange={send(MusicEvent.Query(it))},placeholder={Text(tr(Res.string.search_hint),fontSize=13.sp)},singleLine=true,leadingIcon={Glyph("search",Color.DarkGray)},modifier=Modifier.fillMaxWidth().testTag("search_input"),shape=RoundedCornerShape(5.dp),colors=OutlinedTextFieldDefaults.colors(focusedContainerColor=Color.White,unfocusedContainerColor=Color.White,focusedTextColor=Color.Black,unfocusedTextColor=Color.Black,focusedPlaceholderColor=Color.DarkGray,unfocusedPlaceholderColor=Color.DarkGray))
            Spacer(Modifier.height(12.dp))
            if(s.query.length>=2) Button(onClick={send(MusicEvent.SearchOnline)},enabled=!s.loading,modifier=Modifier.testTag("search_online")) { Text(tr(if(s.loading) Res.string.loading else Res.string.online)) }
            if(s.query.isBlank()) {
                PabloSection(tr(Res.string.browse))
                val genres=s.tracks.map { it.genre }.filter { it.isNotBlank() }.distinct().take(6)
                val colors=listOf(0xFFB53A64,0xFFBA3B25,0xFF86514F,0xFF5038AA,0xFF987447,0xFF80527E)
                for(row in genres.indices.step(2)) Row(Modifier.padding(bottom=12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    for(i in row until minOf(row+2,genres.size)) {
                        val genre=genres[i]; val cover=s.tracks.first { it.genre==genre }.cover
                        Box(Modifier.weight(1f).height(95.dp).clip(RoundedCornerShape(9.dp)).background(Color(colors[i])).clickable { send(MusicEvent.Query(genres[i])) }) {
                            Text(genre,fontWeight=FontWeight.Bold,fontSize=17.sp,modifier=Modifier.padding(12.dp))
                            Art(cover,Modifier.size(55.dp).align(Alignment.BottomEnd))
                        }
                    }
                    if(row+1>=genres.size) Spacer(Modifier.weight(1f))
                }
            } else { PabloSection(tr(Res.string.songs)); if(filtered.isEmpty()) PabloEmptyState(tr(Res.string.no_results),tr(Res.string.try_search)) }
        }
        if(s.query.isNotBlank()) items(filtered,key={it.id}) { PabloSongRow(it,s.current?.id==it.id,send) }
    }
}
@Composable private fun Library(s:MusicState,send:(MusicEvent)->Unit,importMusic:()->Unit,importing:Boolean) {
    val tracks=FilterTracksUseCase()(s.tracks,"",s.favoritesOnly)
    var section by remember { mutableStateOf("all") }
    val albums=tracks.distinctBy { it.album }
    val artists=tracks.flatMap { track -> track.artist.split(',').map(String::trim) }.distinct()
    LazyColumn(Modifier.fillMaxSize().background(BrandGradient),contentPadding=PaddingValues(20.dp)) {
        item {
            PabloBrandHeader(tr(Res.string.library),"search",tr(Res.string.search)) {
                send(MusicEvent.Navigate(Destination.SEARCH))
            }
            Row(Modifier.padding(top=18.dp).horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                listOf("all" to tr(Res.string.all),"albums" to tr(Res.string.albums),"artists" to tr(Res.string.artists),"playlists" to tr(Res.string.playlists)).forEach { (key,label) ->
                    PabloFilterChip(label,section==key) { section=key }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top=14.dp),verticalAlignment=Alignment.CenterVertically) {
                PabloFilterChip(tr(Res.string.favorites),s.favoritesOnly) { send(MusicEvent.ToggleFilter) }
                Spacer(Modifier.weight(1f))
                TextButton(onClick=importMusic,enabled=!importing) { Text(tr(if(importing) Res.string.importing else Res.string.import_music)) }
                IconAction("grid",tr(Res.string.grid)) { send(MusicEvent.ToggleGrid) }
            }
            if(section=="all" || section=="playlists") PabloCollectionRow(tr(Res.string.liked),"${s.tracks.count { it.favorite }} ${tr(Res.string.songs)}",
                Modifier.testTag("liked_playlist"),artwork={ HeartTile(Modifier.size(56.dp)) }) { send(MusicEvent.Navigate(Destination.FAVORITES)) }
            if(section=="all" || section=="playlists") s.library.playlists.forEach { playlist ->
                PabloCollectionRow(playlist.name,"${playlist.trackIds.size} ${tr(Res.string.songs)}",artwork={ HeartTile(Modifier.size(56.dp)) }) { send(MusicEvent.OpenPlaylist(playlist.id)) }
            }
            if(section=="playlists") TextButton(onClick={send(MusicEvent.Navigate(Destination.PLAYLISTS))},modifier=Modifier.testTag("open_playlists")) { Text(tr(Res.string.new_playlist)) }
        }
        if(section=="all" || section=="albums") items(albums,key={it.album}) { album ->
            PabloCollectionRow(album.album,"${tracks.count { it.album==album.album }} ${tr(Res.string.songs)}",artwork={ Art(album.cover,Modifier.size(56.dp)) }) { send(MusicEvent.OpenAlbum(album.album)) }
        }
        if(section=="all" || section=="artists") items(artists,key={it}) { artist ->
            val art=tracks.first { artist in it.artist.split(',').map(String::trim) }.cover
            PabloCollectionRow(artist,tr(Res.string.artists),artwork={ Art(art,Modifier.size(56.dp)) }) { send(MusicEvent.OpenArtist(artist)) }
        }
        if(section=="all" && !s.grid) items(tracks,key={it.id}) { PabloSongRow(it,s.current?.id==it.id,send) }
        if(section=="all" && s.grid) items(tracks.chunked(2)) { row -> Row(horizontalArrangement=Arrangement.spacedBy(14.dp)) { row.forEach { t -> Column(Modifier.weight(1f).padding(bottom=18.dp).clickable { send(MusicEvent.Play(t)); send(MusicEvent.Expand(true)) }) { Art(t.cover,Modifier.fillMaxWidth().aspectRatio(1f)); Text(t.title,fontWeight=FontWeight.Bold,fontSize=13.sp,maxLines=1,modifier=Modifier.padding(top=8.dp)); Text(t.artist,color=Muted,fontSize=11.sp,maxLines=1) } }; if(row.size==1) Spacer(Modifier.weight(1f)) } }
    }
}
@Composable private fun Favorites(s:MusicState,send:(MusicEvent)->Unit) {
    val tracks=s.tracks.filter { it.favorite }
    LazyColumn(Modifier.fillMaxSize().background(BrandGradient),contentPadding=PaddingValues(20.dp)) {
        item {
            IconAction("back",tr(Res.string.back)) { send(MusicEvent.Navigate(Destination.LIBRARY)) }
            Spacer(Modifier.height(18.dp)); HeartTile(Modifier.size(110.dp)); Spacer(Modifier.height(25.dp))
            Text(tr(Res.string.liked),fontSize=31.sp,fontWeight=FontWeight.Black); Spacer(Modifier.height(8.dp))
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("${tracks.size} ${tr(Res.string.songs)}",Modifier.weight(1f),color=Muted,fontSize=12.sp)
                PabloPlayButton(enabled=tracks.isNotEmpty()) { send(MusicEvent.PlayCollection(tracks)) }
            }
            Spacer(Modifier.height(22.dp)); if(tracks.isEmpty()) PabloEmptyState(tr(Res.string.liked),tr(Res.string.favorites_empty))
        }
        items(tracks,key={it.id}) { PabloSongRow(it,s.current?.id==it.id,send) }
    }
}
private fun time(seconds:Int)="${seconds/60}:${(seconds%60).toString().padStart(2,'0')}"
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Player(s:MusicState,send:(MusicEvent)->Unit) {
    val t=s.current ?: return
    var details by remember { mutableStateOf(false) }
    var seeking by remember(t.id) { mutableStateOf<Float?>(null) }
    if(details) AlertDialog(onDismissRequest={details=false},title={Text(t.title)},text={
        Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(t.artist,color=Muted)
            Text(t.album)
            Text(tr(if(t.previewUrl.startsWith("asset://") || t.previewUrl.startsWith("file://")) Res.string.local_full_audio else Res.string.preview_audio),color=Muted)
        }
    },confirmButton={TextButton(onClick={details=false}) { Text(tr(Res.string.close)) }})
    Column(Modifier.fillMaxSize().background(PlayerGradient).verticalScroll(rememberScrollState()).padding(horizontal=24.dp, vertical=16.dp).testTag("full_player")) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            IconAction("down",tr(Res.string.close)) { send(MusicEvent.Expand(false)) }
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) { Text(tr(Res.string.playing_from),fontSize=9.sp,letterSpacing=1.sp,color=Muted); Text(t.album,fontSize=12.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.padding(top=5.dp)) }
            Box(Modifier.testTag("open_queue")) {
                IconAction("library",tr(Res.string.queue)) { send(MusicEvent.Navigate(Destination.QUEUE)) }
            }
        }
        Spacer(Modifier.height(24.dp)); Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center) { Art(t.cover,Modifier.widthIn(max=380.dp).fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp))) }
        Spacer(Modifier.height(22.dp)); Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(t.title,fontSize=23.sp,fontWeight=FontWeight.Bold,maxLines=2); Text(t.artist,fontSize=15.sp,color=Muted,modifier=Modifier.padding(top=7.dp)) }
            IconAction("heart",tr(if(t.favorite) Res.string.remove_favorite else Res.string.add_favorite),if(t.favorite) Red else Muted) { send(MusicEvent.Favorite(t.id)) }
        }
        Spacer(Modifier.height(15.dp)); Slider(value=seeking ?: s.progress,onValueChange={seeking=it},onValueChangeFinished={seeking?.let { send(MusicEvent.Seek(it)) }; seeking=null},
            thumb={ Box(Modifier.size(12.dp).background(Color.White,CircleShape)) },
            track={ state -> SliderDefaults.Track(sliderState=state,modifier=Modifier.height(3.dp),thumbTrackGapSize=0.dp,drawStopIndicator=null,
                colors=SliderDefaults.colors(activeTrackColor=Red,inactiveTrackColor=Color(0xFF66545D))) },
            colors=SliderDefaults.colors(thumbColor=Color.White,activeTrackColor=Red))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(time(seeking?.let { (it*s.duration).toInt() } ?: s.position),fontSize=11.sp,color=Muted); Text(time(s.duration),fontSize=11.sp,color=Muted) }
        Row(Modifier.fillMaxWidth().padding(vertical=18.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            IconAction("shuffle",tr(Res.string.shuffle),if(s.shuffle) Red else Muted) { send(MusicEvent.ToggleShuffle) }
            IconAction("previous",tr(Res.string.previous)) { send(MusicEvent.Previous) }
            FilledIconButton(onClick={send(MusicEvent.TogglePlay)},modifier=Modifier.size(70.dp),colors=IconButtonDefaults.filledIconButtonColors(containerColor=Color.White,contentColor=Color.Black)) { Glyph(if(s.playing) "pause" else "play",Color.Black,Modifier.size(32.dp)) }
            IconAction("next",tr(Res.string.next)) { send(MusicEvent.Next) }
            Box { IconAction("repeat",tr(when(s.playback.repeat) { org.ucb.pablostify.music.domain.model.RepeatMode.OFF -> Res.string.repeat_off; org.ucb.pablostify.music.domain.model.RepeatMode.ALL -> Res.string.repeat_all; else -> Res.string.repeat_one }),if(s.repeat) Red else Muted) { send(MusicEvent.ToggleRepeat) }; if(s.playback.repeat==org.ucb.pablostify.music.domain.model.RepeatMode.ONE) Text("1",color=Red,fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.Center)) }
        }
        if(s.playback.preparing) Text(tr(Res.string.preparing),color=Muted)
        Column(Modifier.fillMaxWidth()) {
            SleepControls(s,send)
            TextButton(onClick={details=true}) { Text(tr(Res.string.options)) }
        }
        if(!t.previewUrl.startsWith("asset://") && !t.previewUrl.startsWith("file://")) Text(tr(if(t.previewUrl.startsWith("asset://") || t.previewUrl.startsWith("file://")) Res.string.local_full_audio else Res.string.preview_audio),fontSize=11.sp,color=Muted,lineHeight=17.sp,modifier=Modifier.background(Color.White.copy(alpha=.04f),RoundedCornerShape(12.dp)).padding(14.dp))
    }
}
@Composable private fun Settings(s:MusicState,send:(MusicEvent)->Unit,request:()->Unit,language:(String)->Unit) {
    val body=tr(Res.string.notification_body); val denied=tr(Res.string.notification_denied)
    Column(Modifier.fillMaxSize().background(BrandGradient).verticalScroll(rememberScrollState()).padding(20.dp)) {
        IconAction("back",tr(Res.string.back)) { send(MusicEvent.Navigate(Destination.HOME)) }
        PabloHeading(tr(Res.string.settings)); TextButton(onClick={send(MusicEvent.Navigate(Destination.ACCOUNT))}) { Text(tr(Res.string.account)) }; PabloSection(tr(Res.string.language))
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) { PabloFilterChip("Español") { language("es") }; PabloFilterChip("English") { language("en") } }
        val appearance=LocalAppearance.current
        val updateAppearance=LocalAppearanceChange.current
        PabloSection(tr(Res.string.appearance))
        Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
            listOf("dark" to Res.string.theme_dark, "light" to Res.string.theme_light, "system" to Res.string.theme_system).forEach { (key,label) ->
                Row(Modifier.fillMaxWidth().clickable { updateAppearance(appearance.copy(theme=key)) },verticalAlignment=Alignment.CenterVertically) {
                    RadioButton(selected=appearance.theme==key,onClick={updateAppearance(appearance.copy(theme=key))})
                    Text(tr(label))
                }
            }
        }
        Text(tr(Res.string.text_size)+" · ${(appearance.textScale*100).toInt()}%",modifier=Modifier.padding(top=12.dp))
        Slider(value=appearance.textScale,onValueChange={updateAppearance(appearance.copy(textScale=it))},valueRange=1f..1.5f,steps=4,modifier=Modifier.testTag("text_scale"))
        Text(tr(Res.string.text_preview),fontSize=16.sp)
        TextButton(onClick={updateAppearance(appearance.copy(textScale=1f))}) { Text(tr(Res.string.text_reset)) }
        PabloSection(tr(Res.string.connections)); Text(tr(when(s.config.source) { "firebase"->Res.string.firebase_active; "cache"->Res.string.firebase_cache; else->Res.string.local_mode }),color=Red,fontSize=14.sp)
        Spacer(Modifier.height(8.dp)); Text(tr(if(s.catalogSynced) Res.string.firestore_synced else Res.string.firestore_local),color=if(s.catalogSynced) Red else Muted,fontSize=14.sp)
        Spacer(Modifier.height(18.dp)); Text(tr(Res.string.rest_info),fontSize=14.sp,lineHeight=22.sp)
        Spacer(Modifier.height(12.dp)); Text(tr(Res.string.storage_info),color=Muted,fontSize=13.sp,lineHeight=20.sp)
        Spacer(Modifier.height(18.dp)); Text(tr(Res.string.localise_info),color=Muted,fontSize=13.sp,lineHeight=20.sp)
        PabloSection(tr(Res.string.notification)); OutlinedButton(onClick=request) { Text(tr(Res.string.permission)) }
        Button(onClick={send(MusicEvent.Notify("PabloStify",body,denied))},modifier=Modifier.testTag("test_notification")) { Text(tr(Res.string.notification)) }
        PabloSection(tr(Res.string.demo)); Text(tr(Res.string.demo_audio),color=Muted,fontSize=13.sp,lineHeight=20.sp)
    }
}
