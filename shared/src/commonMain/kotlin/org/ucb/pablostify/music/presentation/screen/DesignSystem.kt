package org.ucb.pablostify.music.presentation.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import org.jetbrains.compose.resources.painterResource
import org.ucb.pablostify.resources.*

val Red = Color(0xFFEF394C)
val Background: Color @Composable get() = MaterialTheme.colorScheme.background
val Surface: Color @Composable get() = MaterialTheme.colorScheme.surface
val Muted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
val Foreground: Color @Composable get() = MaterialTheme.colorScheme.onBackground
val BrandGradient: Brush @Composable get() = Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, Background), endY=700f)
val PlayerGradient: Brush @Composable get() = BrandGradient
val LocalAppearance = androidx.compose.runtime.staticCompositionLocalOf { org.ucb.pablostify.music.domain.repository.Appearance() }
val LocalAppearanceChange = androidx.compose.runtime.staticCompositionLocalOf<(org.ucb.pablostify.music.domain.repository.Appearance)->Unit> { {} }
@Composable fun PabloTheme(appearance: org.ucb.pablostify.music.domain.repository.Appearance = org.ucb.pablostify.music.domain.repository.Appearance(), change: (org.ucb.pablostify.music.domain.repository.Appearance)->Unit = {}, content: @Composable () -> Unit) {
    val dark = when(appearance.theme) { "light" -> false; "system" -> isSystemInDarkTheme(); else -> true }
    val colors = if(dark) darkColorScheme(primary=Red,secondary=Red,background=Color(0xFF101012),surface=Color(0xFF242426),onBackground=Color.White,onSurface=Color.White,onSurfaceVariant=Color(0xFFA6A6AF),primaryContainer=Color(0xFF49202D))
        else lightColorScheme(primary=Color(0xFFB91E38),secondary=Color(0xFFB91E38),background=Color(0xFFFFF8F8),surface=Color(0xFFF2E7E9),onBackground=Color(0xFF21191B),onSurface=Color(0xFF21191B),onSurfaceVariant=Color(0xFF625258),primaryContainer=Color(0xFFFFD8DF))
    val density=androidx.compose.ui.platform.LocalDensity.current
    MaterialTheme(colorScheme=colors) {
        CompositionLocalProvider(LocalContentColor provides colors.onBackground,
            LocalAppearance provides appearance, LocalAppearanceChange provides change,
            androidx.compose.ui.platform.LocalDensity provides Density(density.density, density.fontScale * appearance.textScale), content=content)
    }
}
@Composable fun Art(name: String, modifier: Modifier = Modifier) {
    if (name.startsWith("https://") || name.startsWith("file://")) {
        coil3.compose.AsyncImage(model=name,contentDescription=null,modifier=modifier.clip(RoundedCornerShape(5.dp)),contentScale=ContentScale.Crop,
            error=painterResource(Res.drawable.origins),placeholder=painterResource(Res.drawable.origins))
        return
    }
    val resource = when (name) {
        "kwaku" -> Res.drawable.kwaku; "silence" -> Res.drawable.silence; "dean" -> Res.drawable.dean
        "pretty" -> Res.drawable.pretty; "passenger" -> Res.drawable.passenger; "hurtless" -> Res.drawable.hurtless
        "sia" -> Res.drawable.sia; "evolve" -> Res.drawable.evolve; "discover" -> Res.drawable.discover
        "hits" -> Res.drawable.hits; "mix" -> Res.drawable.mix; "emotional" -> Res.drawable.emotional
        "pablo_mark" -> Res.drawable.pablo_mark
        "un_verano_sin_ti" -> Res.drawable.un_verano_sin_ti
        else -> Res.drawable.origins
    }
    Image(painterResource(resource), null, modifier.clip(RoundedCornerShape(5.dp)), contentScale = ContentScale.Crop)
}
@Composable fun Glyph(name: String, color: Color = Foreground, modifier: Modifier = Modifier.size(24.dp)) {
    Canvas(modifier) {
        val c = color; val w = size.width; val h = size.height; val sw = w / 12
        fun line(x: Float,y: Float,x2: Float,y2: Float) = drawLine(c,Offset(x*w,y*h),Offset(x2*w,y2*h),sw,StrokeCap.Round)
        when(name) {
            "search" -> { drawCircle(c,w*.3f,Offset(w*.43f,h*.43f),style=Stroke(sw)); line(.65f,.65f,.91f,.91f) }
            "home" -> { val p=Path().apply { moveTo(w*.12f,h*.43f); lineTo(w*.5f,h*.1f); lineTo(w*.88f,h*.43f); lineTo(w*.88f,h*.9f); lineTo(w*.61f,h*.9f); lineTo(w*.61f,h*.6f); lineTo(w*.39f,h*.6f); lineTo(w*.39f,h*.9f); lineTo(w*.12f,h*.9f); close() }; drawPath(p,c) }
            "library" -> { line(.15f,.12f,.15f,.9f); line(.4f,.12f,.4f,.9f); line(.66f,.12f,.88f,.87f) }
            "pause" -> { line(.35f,.2f,.35f,.8f); line(.65f,.2f,.65f,.8f) }
            "play", "next", "previous" -> {
                val previous=name=="previous"
                val p=Path().apply { moveTo(w*(if(previous) .75f else .25f),h*.17f); lineTo(w*(if(previous) .2f else .82f),h*.5f); lineTo(w*(if(previous) .75f else .25f),h*.83f); close() }; drawPath(p,c)
                if(name=="next") line(.88f,.17f,.88f,.83f)
                if(previous) line(.12f,.17f,.12f,.83f)
            }
            "heart" -> { val p=Path().apply { moveTo(w*.5f,h*.9f); cubicTo(-w*.3f,h*.4f,w*.1f,-h*.2f,w*.5f,h*.25f); cubicTo(w*.9f,-h*.2f,w*1.3f,h*.4f,w*.5f,h*.9f) }; drawPath(p,c) }
            "back" -> { line(.7f,.18f,.3f,.5f); line(.3f,.5f,.7f,.82f) }
            "down" -> { line(.16f,.3f,.5f,.65f); line(.5f,.65f,.84f,.3f) }
            "settings" -> { drawCircle(c,w*.32f,style=Stroke(sw)); drawCircle(c,w*.09f); for(i in 0..7) { val a=i*kotlin.math.PI.toFloat()/4; val dx=kotlin.math.cos(a); val dy=kotlin.math.sin(a); drawLine(c,center+Offset(dx*w*.35f,dy*h*.35f),center+Offset(dx*w*.45f,dy*h*.45f),sw) } }
            "grid" -> { for(x in 0..1) for(y in 0..1) drawRect(c,Offset(w*(.1f+x*.5f),h*(.1f+y*.5f)),androidx.compose.ui.geometry.Size(w*.3f,h*.3f),style=Stroke(sw)) }
            "repeat" -> { line(.15f,.3f,.85f,.3f); line(.85f,.3f,.7f,.15f); line(.85f,.3f,.7f,.45f); line(.85f,.7f,.15f,.7f); line(.15f,.7f,.3f,.55f); line(.15f,.7f,.3f,.85f) }
            "shuffle" -> { line(.1f,.2f,.9f,.8f); line(.1f,.8f,.9f,.2f); line(.9f,.2f,.65f,.2f); line(.9f,.8f,.65f,.8f) }
            "bell" -> { val p=Path().apply { moveTo(w*.2f,h*.75f); lineTo(w*.25f,h*.4f); cubicTo(w*.25f,0f,w*.75f,0f,w*.75f,h*.4f); lineTo(w*.8f,h*.75f); close() }; drawPath(p,c,style=Stroke(sw)); drawCircle(c,w*.07f,Offset(w*.5f,h*.9f)) }
            else -> { line(.2f,.3f,.8f,.3f); line(.2f,.5f,.8f,.5f); line(.2f,.7f,.8f,.7f) }
        }
    }
}
@Composable fun IconAction(icon: String, label: String, color: Color = Foreground, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier=Modifier.semantics { contentDescription=label }) { Glyph(icon,color) }
}
@Composable fun HeartTile(modifier: Modifier = Modifier) {
    Box(modifier.background(Brush.linearGradient(listOf(Color(0xFFB91E38),Color(0xFFFFA2AB))),RoundedCornerShape(5.dp)),contentAlignment=Alignment.Center) { Glyph("heart",modifier=Modifier.size(30.dp)) }
}
