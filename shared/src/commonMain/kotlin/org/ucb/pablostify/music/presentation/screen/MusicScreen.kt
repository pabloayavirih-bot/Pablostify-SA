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
fun MusicScreen(s: MusicState, send: (MusicEvent) -> Unit, requestNotifications: () -> Unit, changeLanguage: (String) -> Unit) {
    val snackbar=remember { SnackbarHostState() }
    val message=when(s.message) { "offline" -> tr(Res.string.offline); "audio_error" -> tr(Res.string.audio_error); else -> s.message }
    LaunchedEffect(message) { if(message!=null) { snackbar.showSnackbar(message); send(MusicEvent.DismissMessage) } }
    Box(Modifier.fillMaxSize().background(Background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        if(s.playerExpanded && s.current!=null) {
            Player(s,send)
            SnackbarHost(snackbar,Modifier.align(Alignment.BottomCenter))
        }
        else Scaffold(containerColor=Background, snackbarHost={ SnackbarHost(snackbar) }, bottomBar={
            Column {
                s.current?.let { MiniPlayer(it,s.playing,send) }
                Row(Modifier.fillMaxWidth().background(Color(0xFF0B0B0D)).padding(top=5.dp,bottom=3.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                    listOf(Triple(Destination.HOME,"home",tr(Res.string.home)),Triple(Destination.SEARCH,"search",tr(Res.string.search)),Triple(Destination.LIBRARY,"library",tr(Res.string.library))).forEach { (dest,icon,label) ->
                        val selected=s.destination==dest || (dest==Destination.LIBRARY && s.destination==Destination.FAVORITES)
                        Column(Modifier.weight(1f).testTag("nav_${dest.name}").clickable { send(MusicEvent.Navigate(dest)) }.padding(7.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                            Glyph(icon,if(selected) Color.White else Muted,Modifier.size(23.dp))
                            Spacer(Modifier.height(5.dp)); Text(label,fontSize=10.sp,color=if(selected) Color.White else Muted,fontWeight=FontWeight.Medium)
                        }
                    }
                }
            }
        }) { padding ->
            Box(Modifier.padding(padding)) {
                when(s.destination) {
                    Destination.HOME -> Home(s,send)
                    Destination.SEARCH -> Search(s,send)
                    Destination.LIBRARY -> Library(s,send)
                    Destination.FAVORITES -> Favorites(s,send)
                    Destination.SETTINGS -> Settings(s,send,requestNotifications,changeLanguage)
                }
            }
        }
    }
}
@Composable private fun Heading(text: String, modifier: Modifier=Modifier) { Text(text,modifier,fontSize=23.sp,fontWeight=FontWeight.Bold,color=Color.White) }
@Composable private fun Section(text: String) { Heading(text,Modifier.padding(top=26.dp,bottom=16.dp)) }
@Composable private fun Pill(text: String, selected: Boolean=false, onClick: () -> Unit={}) {
    Text(text,Modifier.clip(RoundedCornerShape(50)).background(if(selected) Red else Surface).clickable(onClick=onClick).padding(horizontal=17.dp,vertical=10.dp),fontSize=12.sp,fontWeight=FontWeight.Medium,color=Color.White)
}
@Composable private fun Home(s: MusicState, send: (MusicEvent)->Unit) {
    LazyColumn(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF481825),Background),endY=550f)),contentPadding=PaddingValues(20.dp)) {
        item {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Image(painterResource(Res.drawable.pablo_mark),contentDescription="Logo de PabloStify",modifier=Modifier.size(36.dp).clip(CircleShape))
                Text("PabloStify",Modifier.weight(1f).padding(start=10.dp),fontWeight=FontWeight.Bold,fontSize=20.sp)
                IconAction("bell",tr(Res.string.notification)) { send(MusicEvent.Navigate(Destination.SETTINGS)) }
                IconAction("settings",tr(Res.string.settings)) { send(MusicEvent.Navigate(Destination.SETTINGS)) }
            }
            Spacer(Modifier.height(24.dp)); Heading(tr(Res.string.greeting)); Text(tr(Res.string.tagline),color=Muted,fontSize=13.sp,modifier=Modifier.padding(top=4.dp,bottom=20.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Pill(tr(Res.string.all),true); Pill(tr(Res.string.music)) { send(MusicEvent.Navigate(Destination.LIBRARY)) }
            }
            Spacer(Modifier.height(20.dp))
            val quick=s.tracks.take(4)
            for(row in 0..2) {
                Row(horizontalArrangement=Arrangement.spacedBy(9.dp),modifier=Modifier.padding(bottom=9.dp)) {
                    for(col in 0..1) {
                        val index=row*2+col
                        val title=if(index==0) tr(Res.string.liked) else if(index==1) tr(Res.string.emotional) else quick.getOrNull(index-2)?.album ?: "Pablo Mix"
                        Row(Modifier.weight(1f).height(60.dp).clip(RoundedCornerShape(6.dp)).background(Surface).clickable {
                            if(index==0) send(MusicEvent.Navigate(Destination.FAVORITES)) else quick.getOrNull((index-1).coerceAtLeast(0))?.let { send(MusicEvent.Play(it)); send(MusicEvent.Expand(true)) }
                        },verticalAlignment=Alignment.CenterVertically) {
                            if(index==0) HeartTile(Modifier.size(60.dp)) else Art(if(index==1) "emotional" else quick.getOrNull(index-2)?.cover ?: "mix",Modifier.size(60.dp))
                            Text(title,Modifier.padding(8.dp),fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            Section(tr(Res.string.new_release))
            val featured=s.tracks.find { it.cover=="hurtless" }
            if(featured!=null) Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).clickable { send(MusicEvent.Play(featured)); send(MusicEvent.Expand(true)) },verticalAlignment=Alignment.CenterVertically) {
                Art("hurtless",Modifier.size(135.dp))
                Column(Modifier.weight(1f).padding(15.dp)) {
                    Text(featured.title,fontSize=14.sp,fontWeight=FontWeight.Bold); Text(featured.artist,color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=5.dp))
                    Spacer(Modifier.height(16.dp)); Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                        Glyph("heart",Muted,Modifier.size(23.dp)); Box(Modifier.size(34.dp).background(Color.White,CircleShape),contentAlignment=Alignment.Center) { Glyph("play",Color.Black,Modifier.size(20.dp)) }
                    }
                }
            }
        }
        if(s.config.recommendations) item {
            Section(tr(Res.string.discover))
            LazyRow(horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                items(listOf("discover","hits","mix")) { art -> Column(Modifier.width(146.dp).clickable { send(MusicEvent.Navigate(Destination.LIBRARY)) }) { Art(art,Modifier.size(146.dp)); Text(tr(Res.string.daily_mix),fontWeight=FontWeight.Bold,fontSize=13.sp,modifier=Modifier.padding(top=10.dp)); Text(tr(Res.string.made_for),color=Muted,fontSize=11.sp) } }
            }
        }
        item { Section(tr(Res.string.recent)) }
        items(s.tracks.take(4),key={it.id}) { TrackRow(it,s.current?.id==it.id,send) }
    }
}
@Composable private fun Search(s: MusicState,send:(MusicEvent)->Unit) {
    val filtered=FilterTracksUseCase()(s.tracks,s.query)
    LazyColumn(contentPadding=PaddingValues(20.dp),modifier=Modifier.fillMaxSize()) {
        item {
            Heading(tr(Res.string.search)); Spacer(Modifier.height(20.dp))
            OutlinedTextField(value=s.query,onValueChange={send(MusicEvent.Query(it))},placeholder={Text(tr(Res.string.search_hint),fontSize=13.sp)},singleLine=true,leadingIcon={Glyph("search",Muted)},modifier=Modifier.fillMaxWidth().testTag("search_input"),shape=RoundedCornerShape(10.dp))
            Spacer(Modifier.height(12.dp))
            if(s.query.length>=2) Button(onClick={send(MusicEvent.SearchOnline)},enabled=!s.loading,modifier=Modifier.testTag("search_online")) { Text(tr(if(s.loading) Res.string.loading else Res.string.online)) }
            if(s.query.isBlank()) {
                Section(tr(Res.string.browse))
                val genres=listOf("Pop","Rock","Indie","Electronic","Acoustic","Afrobeats")
                val colors=listOf(0xFFB53A64,0xFFBA3B25,0xFF86514F,0xFF5038AA,0xFF987447,0xFF80527E)
                for(row in 0..2) Row(Modifier.padding(bottom=12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    for(col in 0..1) { val i=row*2+col
                        Box(Modifier.weight(1f).height(95.dp).clip(RoundedCornerShape(9.dp)).background(Color(colors[i])).clickable { send(MusicEvent.Query(genres[i])) }) {
                            Text(genres[i],fontWeight=FontWeight.Bold,fontSize=17.sp,modifier=Modifier.padding(12.dp))
                            Art(listOf("pretty","evolve","passenger","silence","dean","kwaku")[i],Modifier.size(55.dp).align(Alignment.BottomEnd))
                        }
                    }
                }
            } else { Section(tr(Res.string.songs)); if(filtered.isEmpty()) Empty(tr(Res.string.no_results),tr(Res.string.try_search)) }
        }
        if(s.query.isNotBlank()) items(filtered,key={it.id}) { TrackRow(it,s.current?.id==it.id,send) }
    }
}
@Composable private fun Library(s:MusicState,send:(MusicEvent)->Unit) {
    val tracks=FilterTracksUseCase()(s.tracks,"",s.favoritesOnly)
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp)) {
        item {
            Row(verticalAlignment=Alignment.CenterVertically) { Box(Modifier.size(34.dp).background(Red,CircleShape),contentAlignment=Alignment.Center) { Text("P",fontWeight=FontWeight.Bold) }; Heading(tr(Res.string.library),Modifier.weight(1f).padding(start=12.dp)); IconAction("search",tr(Res.string.search)) { send(MusicEvent.Navigate(Destination.SEARCH)) } }
            Spacer(Modifier.height(22.dp)); Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { Pill(tr(Res.string.all),!s.favoritesOnly) { if(s.favoritesOnly) send(MusicEvent.ToggleFilter) }; Pill(tr(Res.string.favorites),s.favoritesOnly) { send(MusicEvent.ToggleFilter) } }
            Spacer(Modifier.height(14.dp)); Row(verticalAlignment=Alignment.CenterVertically) { Text(tr(Res.string.recent),Modifier.weight(1f),fontSize=12.sp,color=Muted); IconAction("grid",tr(Res.string.grid)) { send(MusicEvent.ToggleGrid) } }
            Row(Modifier.fillMaxWidth().testTag("liked_playlist").clickable { send(MusicEvent.Navigate(Destination.FAVORITES)) }.padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically) {
                HeartTile(Modifier.size(65.dp)); Column(Modifier.padding(start=15.dp)) { Text(tr(Res.string.liked),color=Red,fontWeight=FontWeight.SemiBold,fontSize=15.sp); Text("${s.tracks.count { it.favorite }} ${tr(Res.string.songs)}",color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=6.dp)) }
            }
        }
        if(s.grid) items(tracks.chunked(2)) { row -> Row(horizontalArrangement=Arrangement.spacedBy(14.dp)) { row.forEach { t -> Column(Modifier.weight(1f).padding(bottom=18.dp).clickable { send(MusicEvent.Play(t)); send(MusicEvent.Expand(true)) }) { Art(t.cover,Modifier.fillMaxWidth().aspectRatio(1f)); Text(t.album,fontWeight=FontWeight.Bold,fontSize=13.sp,maxLines=1,modifier=Modifier.padding(top=8.dp)); Text(t.artist,color=Muted,fontSize=11.sp,maxLines=1) } }; if(row.size==1) Spacer(Modifier.weight(1f)) } }
        else items(tracks,key={it.id}) { TrackRow(it,s.current?.id==it.id,send) }
    }
}
@Composable private fun Favorites(s:MusicState,send:(MusicEvent)->Unit) {
    val tracks=s.tracks.filter { it.favorite }
    LazyColumn(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF8E2037),Background),endY=650f)),contentPadding=PaddingValues(20.dp)) {
        item {
            IconAction("back",tr(Res.string.back)) { send(MusicEvent.Navigate(Destination.LIBRARY)) }
            Spacer(Modifier.height(18.dp)); HeartTile(Modifier.size(110.dp)); Spacer(Modifier.height(25.dp))
            Text(tr(Res.string.liked),fontSize=31.sp,fontWeight=FontWeight.Black); Spacer(Modifier.height(8.dp))
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("${tracks.size} ${tr(Res.string.songs)}",Modifier.weight(1f),color=Muted,fontSize=12.sp)
                FloatingActionButton(onClick={tracks.firstOrNull()?.let { send(MusicEvent.Play(it)) }},containerColor=Red,shape=CircleShape) { Glyph("play") }
            }
            Spacer(Modifier.height(22.dp)); if(tracks.isEmpty()) Empty(tr(Res.string.liked),tr(Res.string.favorites_empty))
        }
        items(tracks,key={it.id}) { TrackRow(it,s.current?.id==it.id,send) }
    }
}
@Composable private fun TrackRow(t:Track,active:Boolean,send:(MusicEvent)->Unit) {
    Row(Modifier.fillMaxWidth().testTag("track_${t.id}").clickable { send(MusicEvent.Play(t)) }.padding(vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
        Art(t.cover,Modifier.size(52.dp)); Column(Modifier.weight(1f).padding(horizontal=13.dp)) {
            Text(t.title,fontSize=14.sp,fontWeight=FontWeight.Medium,color=if(active) Red else Color.White,maxLines=1,overflow=TextOverflow.Ellipsis)
            Text(t.artist,color=Muted,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.padding(top=5.dp))
        }
        IconAction("heart",tr(if(t.favorite) Res.string.remove_favorite else Res.string.add_favorite),if(t.favorite) Red else Color(0xFF55555C)) { send(MusicEvent.Favorite(t.id)) }
    }
}
@Composable private fun MiniPlayer(t:Track,playing:Boolean,send:(MusicEvent)->Unit) {
    Column(Modifier.padding(horizontal=8.dp).clip(RoundedCornerShape(9.dp)).background(Color(0xFF39272C)).testTag("mini_player").clickable { send(MusicEvent.Expand(true)) }) {
        Row(Modifier.fillMaxWidth().padding(7.dp),verticalAlignment=Alignment.CenterVertically) {
            Art(t.cover,Modifier.size(41.dp)); Column(Modifier.weight(1f).padding(horizontal=10.dp)) { Text(t.title,fontSize=12.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis); Text(t.artist,color=Muted,fontSize=10.sp,maxLines=1) }
            IconAction("heart",tr(if(t.favorite) Res.string.remove_favorite else Res.string.add_favorite),if(t.favorite) Red else Muted) { send(MusicEvent.Favorite(t.id)) }
            IconAction(if(playing) "pause" else "play",tr(if(playing) Res.string.pause else Res.string.play)) { send(MusicEvent.TogglePlay) }
        }
        Box(Modifier.padding(horizontal=8.dp).fillMaxWidth().height(2.dp).background(Color(0xFF66565D)))
    }
}
private fun time(seconds:Int)="${seconds/60}:${(seconds%60).toString().padStart(2,'0')}"
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Player(s:MusicState,send:(MusicEvent)->Unit) {
    val t=s.current ?: return
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF702536),Color(0xFF22171D),Background))).verticalScroll(rememberScrollState()).padding(24.dp).testTag("full_player")) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            IconAction("down",tr(Res.string.close)) { send(MusicEvent.Expand(false)) }
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) { Text(tr(Res.string.playing_from),fontSize=9.sp,letterSpacing=1.sp,color=Muted); Text("PabloStify",fontSize=12.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=5.dp)) }
            Box(Modifier.size(48.dp))
        }
        Spacer(Modifier.height(40.dp)); Art(t.cover,Modifier.fillMaxWidth().aspectRatio(1f))
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(t.title,fontSize=23.sp,fontWeight=FontWeight.Bold,maxLines=2); Text(t.artist,fontSize=15.sp,color=Muted,modifier=Modifier.padding(top=7.dp)) }
            IconAction("heart",tr(if(t.favorite) Res.string.remove_favorite else Res.string.add_favorite),if(t.favorite) Red else Muted) { send(MusicEvent.Favorite(t.id)) }
        }
        Spacer(Modifier.height(15.dp)); Slider(value=s.progress,onValueChange={send(MusicEvent.Seek(it))},
            thumb={ Box(Modifier.size(12.dp).background(Color.White,CircleShape)) },
            track={ state -> SliderDefaults.Track(sliderState=state,modifier=Modifier.height(3.dp),thumbTrackGapSize=0.dp,drawStopIndicator=null,
                colors=SliderDefaults.colors(activeTrackColor=Red,inactiveTrackColor=Color(0xFF66545D))) },
            colors=SliderDefaults.colors(thumbColor=Color.White,activeTrackColor=Red))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(time(s.position),fontSize=11.sp,color=Muted); Text(time(s.duration),fontSize=11.sp,color=Muted) }
        Row(Modifier.fillMaxWidth().padding(vertical=18.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            IconAction("shuffle",tr(Res.string.shuffle),if(s.shuffle) Red else Muted) { send(MusicEvent.ToggleShuffle) }
            IconAction("previous",tr(Res.string.previous)) { send(MusicEvent.Previous) }
            FilledIconButton(onClick={send(MusicEvent.TogglePlay)},modifier=Modifier.size(70.dp),colors=IconButtonDefaults.filledIconButtonColors(containerColor=Color.White,contentColor=Color.Black)) { Glyph(if(s.playing) "pause" else "play",Color.Black,Modifier.size(32.dp)) }
            IconAction("next",tr(Res.string.next)) { send(MusicEvent.Next) }
            IconAction("repeat",tr(Res.string.repeat),if(s.repeat) Red else Muted) { send(MusicEvent.ToggleRepeat) }
        }
        Text(tr(if(t.previewUrl.startsWith("asset://")) Res.string.local_full_audio else Res.string.demo_audio),fontSize=11.sp,color=Muted,lineHeight=17.sp,modifier=Modifier.background(Color.White.copy(alpha=.04f),RoundedCornerShape(12.dp)).padding(14.dp))
    }
}
@Composable private fun Empty(title:String,body:String) { Column(Modifier.padding(vertical=35.dp)) { Text(title,fontWeight=FontWeight.Bold,fontSize=18.sp); Text(body,color=Muted,fontSize=13.sp,modifier=Modifier.padding(top=8.dp)) } }
@Composable private fun Settings(s:MusicState,send:(MusicEvent)->Unit,request:()->Unit,language:(String)->Unit) {
    val body=tr(Res.string.notification_body); val denied=tr(Res.string.notification_denied)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        IconAction("back",tr(Res.string.back)) { send(MusicEvent.Navigate(Destination.HOME)) }
        Heading(tr(Res.string.settings)); Section(tr(Res.string.language))
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) { Pill("Español") { language("es") }; Pill("English") { language("en") } }
        Section(tr(Res.string.connections)); Text(tr(when(s.config.source) { "firebase"->Res.string.firebase_active; "cache"->Res.string.firebase_cache; else->Res.string.local_mode }),color=Red,fontSize=14.sp)
        Spacer(Modifier.height(8.dp)); Text(tr(if(s.catalogSynced) Res.string.firestore_synced else Res.string.firestore_local),color=if(s.catalogSynced) Red else Muted,fontSize=14.sp)
        Spacer(Modifier.height(18.dp)); Text(tr(Res.string.rest_info),fontSize=14.sp,lineHeight=22.sp)
        Spacer(Modifier.height(12.dp)); Text(tr(Res.string.storage_info),color=Muted,fontSize=13.sp,lineHeight=20.sp)
        Spacer(Modifier.height(18.dp)); Text(tr(Res.string.localise_info),color=Muted,fontSize=13.sp,lineHeight=20.sp)
        Section(tr(Res.string.notification)); OutlinedButton(onClick=request) { Text(tr(Res.string.permission)) }
        Button(onClick={send(MusicEvent.Notify("PabloStify",body,denied))},modifier=Modifier.testTag("test_notification")) { Text(tr(Res.string.notification)) }
        Section(tr(Res.string.demo)); Text(tr(Res.string.demo_audio),color=Muted,fontSize=13.sp,lineHeight=20.sp)
    }
}
