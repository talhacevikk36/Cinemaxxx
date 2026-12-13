package com.cinemaxx.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CinemaxxApp() }
    }
}

sealed interface Screen {
    object Splash : Screen
    object Picker : Screen
    object Home : Screen
    data class Detail(val item: Item) : Screen
}

@Composable
fun CinemaxxApp() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var screen by remember { mutableStateOf<Screen>(Screen.Splash) }
    var selected by remember { mutableStateOf<List<DetectedApp>>(emptyList()) }
    var extras by remember { mutableStateOf<List<Extra>>(emptyList()) }
    var appIds by remember { mutableStateOf<Map<String, List<Int>>>(emptyMap()) }
    var rows by remember { mutableStateOf<List<Pair<String, List<Item>>>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(selected) {
        if (selected.isEmpty()) return@LaunchedEffect
        rows = null
        error = null
        try {
            val idx = Tmdb.providerIndex()
            val map = selected.associate { a ->
                a.known.id to idx.filter { (_, n) ->
                    val nn = n.lowercase().replace(" ", "").replace("+", "")
                    a.known.tmdbKeys.any { keyMatch(nn, it) }
                }.map { it.first }
            }
            appIds = map
            val ids = map.values.flatten().distinct()
            if (ids.isEmpty()) error("Seçtiğin platformlar TMDB'de bulunamadı")
            val since = LocalDate.now().minusMonths(6).toString()
            val top = mapOf("vote_average.gte" to "7.5", "vote_count.gte" to "500", "sort_by" to "vote_average.desc")
            fun genre(g: String) = mapOf("with_genres" to g)
            val defs = listOf(
                Triple("Şimdi Popüler Filmler", false, emptyMap<String, String>()),
                Triple("Popüler Diziler", true, emptyMap()),
                Triple("Yeni Çıkan Filmler", false, mapOf("primary_release_date.gte" to since)),
                Triple("Yeni Diziler", true, mapOf("first_air_date.gte" to since)),
                Triple("Eleştirmenlerin Favorisi Filmler", false, top),
                Triple("Eleştirmenlerin Favorisi Diziler", true, top),
                Triple("Aksiyon", false, genre("28")),
                Triple("Komedi", false, genre("35")),
                Triple("Korku", false, genre("27")),
                Triple("Bilim Kurgu", false, genre("878")),
            )
            rows = coroutineScope {
                defs.map { (t, tv, ex) -> async { t to Tmdb.discover(tv, ids, ex) } }.awaitAll()
            }.filter { it.second.isNotEmpty() }
        } catch (e: Exception) {
            error = e.message ?: "Bağlantı hatası"
        }
    }

    Box(Modifier.fillMaxSize().background(BG)) {
        when (val s = screen) {
            Screen.Splash -> SplashScreen {
                val saved = prefs.selected()
                val det = detectApps(ctx).filter { it.known.id in saved }
                if (det.isNotEmpty()) { selected = det; extras = prefs.extras(); screen = Screen.Home } else screen = Screen.Picker
            }
            Screen.Picker -> {
                val det = remember { detectApps(ctx).ifEmpty { KnownApps.map { DetectedApp(it, "") } } }
                val others = remember { detectAllApps(ctx, det.map { it.pkg }.toSet()) }
                PickerScreen(det, others, prefs.selected(), prefs.extras().map { it.pkg }.toSet()) { chosen, ex ->
                    prefs.save(chosen.map { it.known.id }.toSet())
                    prefs.saveExtras(ex)
                    selected = chosen
                    extras = ex
                    screen = Screen.Home
                }
            }
            Screen.Home -> HomeScreen(rows, error, listState,
                shortcuts = selected.filter { it.pkg.isNotEmpty() }.map { it.known.name to it.pkg } + extras.map { it.label to it.pkg },
                onItem = { screen = Screen.Detail(it) },
                onChange = { screen = Screen.Picker })
            is Screen.Detail -> {
                BackHandler { screen = Screen.Home }
                DetailScreen(s.item, selected, appIds) { screen = Screen.Home }
            }
        }
    }
}
