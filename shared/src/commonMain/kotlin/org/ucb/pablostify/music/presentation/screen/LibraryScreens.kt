package org.ucb.pablostify.music.presentation.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import org.jetbrains.compose.resources.stringResource as tr
import org.ucb.pablostify.resources.*
import org.ucb.pablostify.music.domain.model.*
import org.ucb.pablostify.music.presentation.viewmodel.*

@Composable internal fun AlbumShelf(s:MusicState,send:(MusicEvent)->Unit) {
    LazyRow(horizontalArrangement=Arrangement.spacedBy(PabloUi.itemSpacing),modifier=Modifier.padding(vertical=12.dp)) {
        items(s.tracks.distinctBy { it.album }) { track ->
            PabloAlbumCard(track) { send(MusicEvent.OpenAlbum(track.album)) }
        }
    }
}
@Composable internal fun ArtistShelf(s:MusicState,send:(MusicEvent)->Unit) {
    Text(tr(Res.string.artists),fontSize=20.sp,fontWeight=FontWeight.Bold)
    LazyRow { items(s.tracks.flatMap { it.artist.split(',').map(String::trim) }.distinct()) { artist ->
        TextButton(onClick={send(MusicEvent.OpenArtist(artist))}) { Text(artist) }
    } }
}
@Composable private fun Back(send:(MusicEvent)->Unit, title:String) {
    PabloTopBar(title,tr(Res.string.back)) { send(MusicEvent.Navigate(Destination.LIBRARY)) }
}
@Composable internal fun PlaylistsScreen(s:MusicState,send:(MusicEvent)->Unit) {
    var creating by remember { mutableStateOf(false) }
    if(creating) NameDialog("",{creating=false}) { send(MusicEvent.CreatePlaylist(it)); creating=false }
    LazyColumn(Modifier.fillMaxSize().testTag("playlists_screen").background(Brush.verticalGradient(listOf(Color(0xFF302137),Background),endY=650f)),contentPadding=PaddingValues(20.dp)) {
        item {
            Back(send,tr(Res.string.playlists))
            Row(Modifier.fillMaxWidth().padding(vertical=18.dp),verticalAlignment=Alignment.CenterVertically) {
                Text("${s.library.playlists.size} ${tr(Res.string.playlists)}",Modifier.weight(1f),color=Muted)
                Button(onClick={creating=true},modifier=Modifier.testTag("create_playlist")) { Text(tr(Res.string.new_playlist)) }
            }
            if(s.library.playlists.isEmpty()) PabloEmptyState(tr(Res.string.playlists),tr(Res.string.empty_playlists))
        }
        items(s.library.playlists,key={it.id}) { p ->
            PabloCollectionRow(p.name,"${p.trackIds.size} ${tr(Res.string.songs)}",Modifier.testTag("playlist_${p.id}"),
                artwork={ HeartTile(Modifier.size(PabloUi.rowArt)) }) {
                send(MusicEvent.OpenPlaylist(p.id))
            }
        }
    }
}
@Composable private fun NameDialog(initial:String,dismiss:()->Unit,save:(String)->Unit) {
    var name by remember { mutableStateOf(initial) }
    AlertDialog(onDismissRequest=dismiss,title={Text(tr(Res.string.playlist_name))},
        text={OutlinedTextField(name,{name=it.take(80)},singleLine=true,modifier=Modifier.testTag("playlist_name"))},
        confirmButton={TextButton(onClick={save(name.trim())},enabled=name.isNotBlank(),modifier=Modifier.testTag("save_playlist_name")) { Text(tr(Res.string.save)) }},
        dismissButton={TextButton(onClick=dismiss) { Text(tr(Res.string.cancel)) }})
}
@Composable internal fun CollectionScreen(s:MusicState,send:(MusicEvent)->Unit) {
    val playlist=s.library.playlists.find { it.id==s.selectedPlaylist }.takeIf { s.destination==Destination.PLAYLIST }
    val tracks=if(s.destination==Destination.PLAYLIST) playlist?.trackIds?.mapNotNull { id -> s.tracks.find { it.id==id } }.orEmpty()
        else s.tracks.filter { if(s.collectionArtist) s.collectionTitle in it.artist.split(',').map(String::trim) else it.album==s.collectionTitle }
    var renaming by remember { mutableStateOf(false) }; var deleting by remember { mutableStateOf(false) }; var adding by remember { mutableStateOf(false) }
    if(renaming && playlist!=null) NameDialog(playlist.name,{renaming=false}) { send(MusicEvent.RenamePlaylist(playlist.id,it)); renaming=false }
    if(deleting && playlist!=null) AlertDialog(onDismissRequest={deleting=false},text={Text(tr(Res.string.delete_confirm))},
        confirmButton={TextButton(onClick={send(MusicEvent.DeletePlaylist(playlist.id)); deleting=false}) { Text(tr(Res.string.delete)) }},
        dismissButton={TextButton(onClick={deleting=false}) { Text(tr(Res.string.cancel)) }})
    if(adding && playlist!=null) AlertDialog(onDismissRequest={adding=false},title={Text(tr(Res.string.add_playlist))},text={
        Column(Modifier.heightIn(max=360.dp).verticalScroll(rememberScrollState())) {
            s.tracks.filter { it.id !in playlist.trackIds }.forEach { track ->
                PabloCollectionRow(track.title,track.artist,Modifier.testTag("add_track_${track.id}"),artwork={ Art(track.cover,Modifier.size(PabloUi.rowArt)) }) {
                    send(MusicEvent.AddToPlaylist(playlist.id,track.id)); adding=false
                }
            }
        }
    },confirmButton={TextButton(onClick={adding=false}) { Text(tr(Res.string.close)) }})
    LazyColumn(Modifier.fillMaxSize().testTag("collection_screen").background(Brush.verticalGradient(listOf(Color(0xFF302137),Background),endY=700f)),contentPadding=PaddingValues(20.dp)) {
        item {
            Back(send,playlist?.name ?: s.collectionTitle)
            tracks.firstOrNull()?.let { track ->
                Box(Modifier.fillMaxWidth().padding(top=22.dp,bottom=20.dp),contentAlignment=Alignment.Center) { Art(track.cover,Modifier.size(220.dp)) }
            }
            Text(playlist?.name ?: s.collectionTitle,fontSize=29.sp,fontWeight=FontWeight.Black)
            Row(Modifier.fillMaxWidth().padding(top=10.dp,bottom=18.dp),verticalAlignment=Alignment.CenterVertically) {
                Text("${tracks.size} ${tr(Res.string.songs)}",Modifier.weight(1f),color=Muted)
                Box(Modifier.testTag("play_collection")) { PabloPlayButton(enabled=tracks.isNotEmpty()) { send(MusicEvent.PlayCollection(tracks)) } }
            }
            if(playlist!=null) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                TextButton(onClick={adding=true},modifier=Modifier.testTag("add_to_playlist")) { Text(tr(Res.string.add_playlist)) }
                TextButton(onClick={renaming=true}) { Text(tr(Res.string.rename)) }
                TextButton(onClick={deleting=true}) { Text(tr(Res.string.delete)) }
            }
            if(tracks.isEmpty()) PabloEmptyState(playlist?.name ?: s.collectionTitle,tr(Res.string.empty_playlist))
        }
        itemsIndexed(tracks,key={_,t->t.id}) { index,t ->
            PabloSongRow(t,s.current?.id==t.id) { event -> if(event is MusicEvent.Play) send(MusicEvent.PlayCollection(tracks,index)) else send(event) }
            if(playlist!=null) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End) {
                TextButton(onClick={send(MusicEvent.MovePlaylist(playlist.id,index,index-1))},enabled=index>0 && !s.busy,modifier=Modifier.testTag("playlist_up_$index")) { Text(tr(Res.string.move_up)) }
                TextButton(onClick={send(MusicEvent.MovePlaylist(playlist.id,index,index+1))},enabled=index<tracks.lastIndex && !s.busy,modifier=Modifier.testTag("playlist_down_$index")) { Text(tr(Res.string.move_down)) }
                TextButton(onClick={send(MusicEvent.RemoveFromPlaylist(playlist.id,t.id))},enabled=!s.busy,modifier=Modifier.testTag("playlist_remove_$index")) { Text(tr(Res.string.remove)) }
            }
        }
    }
}
@Composable internal fun TrackOptions(track:Track,s:MusicState,send:(MusicEvent)->Unit) {
    AlertDialog(onDismissRequest={send(MusicEvent.Options(null))},title={Text(track.title)},text={
        Column(Modifier.verticalScroll(rememberScrollState())) {
            TextButton(onClick={send(MusicEvent.OpenAlbum(track.album))}) { Text(tr(Res.string.albums)+": "+track.album) }
            track.artist.split(',').map(String::trim).forEach { artist -> TextButton(onClick={send(MusicEvent.OpenArtist(artist))}) { Text(artist) } }
            TextButton(onClick={send(MusicEvent.Enqueue(track,true))}) { Text(tr(Res.string.play_next)) }
            TextButton(onClick={send(MusicEvent.Enqueue(track,false))}) { Text(tr(Res.string.add_queue)) }
            Text(tr(Res.string.add_playlist),fontWeight=FontWeight.Bold)
            s.library.playlists.forEach { p -> TextButton(onClick={send(MusicEvent.AddToPlaylist(p.id,track.id))},enabled=!s.busy) { Text(p.name) } }
            if(s.library.playlists.isEmpty()) TextButton(onClick={send(MusicEvent.Options(null)); send(MusicEvent.Navigate(Destination.PLAYLISTS))}) { Text(tr(Res.string.new_playlist)) }
        }
    },confirmButton={TextButton(onClick={send(MusicEvent.Options(null))}) { Text(tr(Res.string.close)) }})
}
@Composable internal fun QueueScreen(s:MusicState,send:(MusicEvent)->Unit) {
    LazyColumn(Modifier.fillMaxSize().testTag("queue_screen").background(Brush.verticalGradient(listOf(Color(0xFF302137),Background),endY=650f)),contentPadding=PaddingValues(20.dp)) {
        item {
            Back(send,tr(Res.string.queue))
            Text("${s.playback.queue.size} ${tr(Res.string.songs)}",color=Muted,modifier=Modifier.padding(vertical=18.dp))
            if(s.playback.queue.isEmpty()) PabloEmptyState(tr(Res.string.queue),tr(Res.string.empty_queue))
        }
        itemsIndexed(s.playback.queue) { index,t ->
            PabloSongRow(t,index==s.playback.index) { event -> if(event is MusicEvent.Play) send(MusicEvent.QueueSelect(index)) else send(event) }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End) {
                TextButton(onClick={send(MusicEvent.QueueMove(index,index-1))},enabled=index>0,modifier=Modifier.testTag("queue_up_$index")) { Text(tr(Res.string.move_up)) }
                TextButton(onClick={send(MusicEvent.QueueMove(index,index+1))},enabled=index<s.playback.queue.lastIndex,modifier=Modifier.testTag("queue_down_$index")) { Text(tr(Res.string.move_down)) }
                TextButton(onClick={send(MusicEvent.QueueRemove(index))},modifier=Modifier.testTag("queue_remove_$index")) { Text(tr(Res.string.remove)) }
            }
        }
    }
}
@Composable internal fun SleepControls(s:MusicState,send:(MusicEvent)->Unit) {
    var expanded by remember { mutableStateOf(false) }
    TextButton(onClick={expanded=!expanded}) { Text(tr(Res.string.sleep_timer)+if(s.playback.sleepRemaining>0) " · ${s.playback.sleepRemaining/60}:${(s.playback.sleepRemaining%60).toString().padStart(2,'0')}" else "") }
    if(expanded) {
        Row { listOf(5,15,30,60).forEach { minutes -> TextButton(onClick={send(MusicEvent.Sleep(minutes)); expanded=false}) { Text("$minutes ${tr(Res.string.minutes)}") } } }
        TextButton(onClick={send(MusicEvent.Sleep(0)); expanded=false}) { Text(tr(Res.string.timer_off)) }
    }
}
@Composable internal fun AccountScreen(s:MusicState,send:(MusicEvent)->Unit) {
    var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }; var restore by remember { mutableStateOf(false) }
    if(restore) AlertDialog(onDismissRequest={restore=false},text={Text(tr(Res.string.backup_confirm))},
        confirmButton={TextButton(onClick={send(MusicEvent.Download); restore=false}) { Text(tr(Res.string.backup_download)) }},
        dismissButton={TextButton(onClick={restore=false}) { Text(tr(Res.string.cancel)) }})
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).testTag("account_screen")) {
        Back(send,tr(Res.string.account)); Spacer(Modifier.height(16.dp))
        if(s.email==null) {
            OutlinedTextField(email,{email=it},label={Text(tr(Res.string.email))},singleLine=true,modifier=Modifier.fillMaxWidth())
            OutlinedTextField(password,{password=it},label={Text(tr(Res.string.password))},visualTransformation=PasswordVisualTransformation(),singleLine=true,modifier=Modifier.fillMaxWidth())
            Row {
                Button(onClick={send(MusicEvent.Login(email,password,false)); password=""},enabled=!s.busy && email.contains('@') && password.length>=6) { Text(tr(Res.string.login)) }
                TextButton(onClick={send(MusicEvent.Login(email,password,true)); password=""},enabled=!s.busy && email.contains('@') && password.length>=6) { Text(tr(Res.string.register)) }
            }
            TextButton(onClick={send(MusicEvent.ResetPassword(email))},enabled=!s.busy && email.contains('@')) { Text(tr(Res.string.reset_password)) }
        } else {
            Text(s.email,fontSize=18.sp)
            Text(tr(Res.string.backup_info),modifier=Modifier.padding(vertical=16.dp),color=Muted)
            Button(onClick={send(MusicEvent.Upload)},enabled=!s.busy) { Text(tr(Res.string.backup_upload)) }
            OutlinedButton(onClick={restore=true},enabled=!s.busy) { Text(tr(Res.string.backup_download)) }
            TextButton(onClick={send(MusicEvent.Logout)},enabled=!s.busy) { Text(tr(Res.string.logout)) }
        }
        if(s.busy) CircularProgressIndicator(Modifier.padding(16.dp))
    }
}
