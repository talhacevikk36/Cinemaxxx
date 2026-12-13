package com.cinemaxx.tv

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import androidx.tv.material3.Text as TvText

val BG = Color(0xFF0B0B0F)
val GOLD = Color(0xFFE5B64B)
val RED = Color(0xFFB0121B)
val PANEL = Color(0xFF1A1A22)

@Composable
fun Txt(text: String, size: Int = 16, weight: FontWeight = FontWeight.Normal, color: Color = Color.White,
        modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) {
    TvText(text, modifier, color = color, fontSize = size.sp, fontWeight = weight, maxLines = maxLines)
}

@Composable
fun Reel(size: Dp) {
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2
        val c = center
        drawCircle(GOLD, r, c)
        for (i in 0 until 5) {
            val a = Math.toRadians(72.0 * i - 90).toFloat()
            drawCircle(BG, r * 0.2f, Offset(c.x + cos(a) * r * 0.58f, c.y + sin(a) * r * 0.58f))
        }
        drawCircle(BG, r * 0.16f, c)
        drawCircle(GOLD, r * 0.07f, c)
    }
}

@Composable
fun CinemaxxLogo(scale: Float = 1f) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Reel((56 * scale).dp)
        Spacer(Modifier.width((14 * scale).dp))
        androidx.compose.foundation.text.BasicText(
            "CINEMAXX",
            style = TextStyle(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFE08A), GOLD, Color(0xFFB8860B))),
                fontSize = (44 * scale).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (6 * scale).sp,
            ),
        )
    }
}

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val open = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(500)
        open.animateTo(1f, tween(1900, easing = FastOutSlowInEasing))
        delay(800)
        onDone()
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(BG), contentAlignment = Alignment.Center) {
        CinemaxxLogo(1.6f)
        val half = maxWidth / 2
        val curtain = Brush.horizontalGradient(listOf(Color(0xFF4A070D), Color(0xFF9E1B24), Color(0xFF4A070D)))
        Box(Modifier.align(Alignment.CenterStart).width(half * (1f - open.value)).fillMaxHeight().background(curtain))
        Box(Modifier.align(Alignment.CenterEnd).width(half * (1f - open.value)).fillMaxHeight().background(curtain))
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PickerScreen(apps: List<DetectedApp>, saved: Set<String>, onDone: (List<DetectedApp>) -> Unit) {
    val chosen = remember { mutableStateListOf<String>().apply { addAll(if (saved.isEmpty()) apps.map { it.known.id } else saved) } }
    Column(Modifier.fillMaxSize().padding(48.dp)) {
        CinemaxxLogo(0.7f)
        Spacer(Modifier.height(24.dp))
        Txt("Hangi platformları birleştirelim?", 30, FontWeight.Bold)
        Txt("Birleşik kataloğa katılacak uygulamaları seç.", 16, color = Color(0xFFAAAAAA))
        Spacer(Modifier.height(20.dp))
        LazyVerticalGrid(GridCells.Adaptive(220.dp), Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(8.dp)) {
            items(apps) { a ->
                val on = a.known.id in chosen
                Card(
                    onClick = { if (on) chosen.remove(a.known.id) else chosen.add(a.known.id) },
                    modifier = Modifier.height(90.dp),
                    colors = CardDefaults.colors(containerColor = if (on) Color(0xFF3A2A08) else PANEL,
                        focusedContainerColor = if (on) Color(0xFF5A4210) else Color(0xFF2A2A35)),
                    border = CardDefaults.border(focusedBorder = Border(BorderStroke(3.dp, GOLD)),
                        border = Border(BorderStroke(if (on) 2.dp else 0.dp, GOLD))),
                ) {
                    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.CenterStart) {
                        Column {
                            Txt(a.known.name, 22, FontWeight.Bold)
                            Txt(if (on) "✓ Seçili" else "Seçilmedi", 14, color = if (on) GOLD else Color.Gray)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { onDone(apps.filter { it.known.id in chosen }) },
            enabled = chosen.isNotEmpty(),
            colors = ButtonDefaults.colors(containerColor = RED, contentColor = Color.White,
                focusedContainerColor = GOLD, focusedContentColor = Color.Black),
        ) { Txt("Devam  ▶", 20, FontWeight.Bold, color = Color.Unspecified) }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen(
    rows: List<Pair<String, List<Item>>>?, error: String?, listState: LazyListState,
    onItem: (Item) -> Unit, onChange: () -> Unit,
) {
    if (rows == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CinemaxxLogo(1f)
                Spacer(Modifier.height(24.dp))
                Txt(error ?: "Vizyon hazırlanıyor…", 20, color = if (error != null) Color(0xFFFF6B6B) else GOLD)
                if (error != null) {
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onChange) { Txt("Platformları Değiştir", 18, color = Color.Unspecified) }
                }
            }
        }
        return
    }
    val hero = rows.firstOrNull()?.second?.firstOrNull { it.backdrop != null }
    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { fr.requestFocus() } }

    LazyColumn(Modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(bottom = 40.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(430.dp)) {
                AsyncImage(Tmdb.img(hero?.backdrop, "w1280"), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(BG, BG.copy(alpha = 0.6f), Color.Transparent))))
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, BG))))
                Box(Modifier.padding(start = 48.dp, top = 24.dp)) { CinemaxxLogo(0.6f) }
                Column(Modifier.align(Alignment.BottomStart).padding(start = 48.dp, bottom = 32.dp).width(560.dp)) {
                    if (hero != null) {
                        Txt(hero.title, 40, FontWeight.Bold, maxLines = 2)
                        Txt("★ %.1f   •   %s".format(hero.rating, hero.year), 16, color = GOLD)
                        Spacer(Modifier.height(8.dp))
                        Txt(hero.overview, 16, color = Color(0xFFDDDDDD), maxLines = 3)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (hero != null) Button(
                            onClick = { onItem(hero) }, modifier = Modifier.focusRequester(fr),
                            colors = ButtonDefaults.colors(containerColor = RED, contentColor = Color.White,
                                focusedContainerColor = GOLD, focusedContentColor = Color.Black),
                        ) { Txt("▶  Detaylar", 18, FontWeight.Bold, color = Color.Unspecified) }
                        Button(onClick = onChange) { Txt("Platformlar", 18, color = Color.Unspecified) }
                    }
                }
            }
        }
        items(rows) { (title, list) ->
            Txt(title, 22, FontWeight.Bold, modifier = Modifier.padding(start = 48.dp, top = 16.dp, bottom = 8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 48.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(list) { it ->
                    Column(Modifier.width(160.dp)) {
                        Card(onClick = { onItem(it) },
                            scale = CardDefaults.scale(focusedScale = 1.1f),
                            border = CardDefaults.border(focusedBorder = Border(BorderStroke(3.dp, GOLD)))) {
                            AsyncImage(Tmdb.img(it.poster), it.title, Modifier.size(160.dp, 240.dp), contentScale = ContentScale.Crop)
                        }
                        Spacer(Modifier.height(6.dp))
                        Txt(it.title, 14, maxLines = 1)
                    }
                }
            }
        }
        item {
            Txt("This product uses the TMDB API but is not endorsed or certified by TMDB.", 12, color = Color.Gray,
                modifier = Modifier.padding(start = 48.dp, top = 24.dp))
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DetailScreen(item: Item, apps: List<DetectedApp>, appIds: Map<String, List<Int>>, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var avail by remember { mutableStateOf<Set<Int>?>(null) }
    LaunchedEffect(item) { avail = runCatching { Tmdb.itemProviders(item) }.getOrDefault(emptySet()) }
    val matching = apps.filter { a -> appIds[a.known.id].orEmpty().any { it in (avail ?: emptySet()) } }
    val fr = remember { FocusRequester() }
    LaunchedEffect(matching.size, avail) { if (avail != null) runCatching { fr.requestFocus() } }

    Box(Modifier.fillMaxSize()) {
        AsyncImage(Tmdb.img(item.backdrop ?: item.poster, "w1280"), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
            alpha = 0.55f)
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(BG, BG.copy(alpha = 0.85f), Color.Transparent))))
        Row(Modifier.fillMaxSize().padding(48.dp), verticalAlignment = Alignment.CenterVertically) {
            Card(onClick = {}, modifier = Modifier.size(240.dp, 360.dp)) {
                AsyncImage(Tmdb.img(item.poster), item.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
            Spacer(Modifier.width(40.dp))
            Column(Modifier.weight(1f)) {
                Txt(if (item.isTv) "DİZİ" else "FİLM", 14, FontWeight.Bold, color = RED)
                Txt(item.title, 40, FontWeight.Bold, maxLines = 2)
                Txt("★ %.1f   •   %s".format(item.rating, item.year), 18, color = GOLD)
                Spacer(Modifier.height(12.dp))
                Txt(item.overview.ifEmpty { "Özet bulunamadı." }, 17, color = Color(0xFFDDDDDD), maxLines = 7)
                Spacer(Modifier.height(24.dp))
                when {
                    avail == null -> Txt("Platformlar kontrol ediliyor…", 16, color = GOLD)
                    matching.isEmpty() -> {
                        Txt("Seçtiğin platformlarda bulunamadı. Yine de bir uygulamayı açabilirsin:", 15, color = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            apps.forEachIndexed { i, a ->
                                Button(onClick = { launchApp(ctx, a.pkg) },
                                    modifier = if (i == 0) Modifier.focusRequester(fr) else Modifier) {
                                    Txt(a.known.name, 16, color = Color.Unspecified)
                                }
                            }
                        }
                    }
                    else -> {
                        Txt("Şurada izle:", 15, color = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            matching.forEachIndexed { i, a ->
                                Button(onClick = { launchApp(ctx, a.pkg) },
                                    modifier = if (i == 0) Modifier.focusRequester(fr) else Modifier,
                                    colors = ButtonDefaults.colors(containerColor = RED, contentColor = Color.White,
                                        focusedContainerColor = GOLD, focusedContentColor = Color.Black)) {
                                    Txt("▶  ${a.known.name}", 18, FontWeight.Bold, color = Color.Unspecified)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = onBack) { Txt("← Geri", 16, color = Color.Unspecified) }
            }
        }
    }
}
