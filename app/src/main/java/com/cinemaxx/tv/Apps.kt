package com.cinemaxx.tv

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.widget.Toast

data class KnownApp(
    val id: String,
    val name: String,
    val packages: List<String>,
    val labelKeys: List<String>,
    val tmdbKeys: List<String>,
)

data class DetectedApp(val known: KnownApp, val pkg: String)

val KnownApps = listOf(
    KnownApp("netflix", "Netflix", listOf("com.netflix.ninja"), listOf("netflix"), listOf("netflix")),
    KnownApp("prime", "Prime Video", listOf("com.amazon.amazonvideo.livingroom", "com.amazon.avod.thirdpartyclient"), listOf("primevideo"), listOf("amazonprime", "primevideo")),
    KnownApp("disney", "Disney+", listOf("com.disney.disneyplus"), listOf("disney"), listOf("disney")),
    KnownApp("apple", "Apple TV+", listOf("com.apple.atve.androidtv.appletv"), listOf("appletv"), listOf("appletv")),
    KnownApp("max", "Max", listOf("com.wbd.stream", "com.hbo.hbonow"), listOf("max", "hbo"), listOf("max", "hbomax")),
    KnownApp("blutv", "BluTV", emptyList(), listOf("blutv", "blu"), listOf("blutv")),
    KnownApp("exxen", "Exxen", emptyList(), listOf("exxen"), listOf("exxen")),
    KnownApp("gain", "Gain", emptyList(), listOf("gain"), listOf("gain")),
    KnownApp("tod", "TOD", emptyList(), listOf("tod"), listOf("tod")),
    KnownApp("tabii", "Tabii", emptyList(), listOf("tabii"), listOf("tabii")),
    KnownApp("mubi", "MUBI", emptyList(), listOf("mubi"), listOf("mubi")),
)

fun keyMatch(text: String, key: String): Boolean =
    text == key || (key.length >= 4 && text.contains(key))

fun detectApps(ctx: Context): List<DetectedApp> {
    val pm = ctx.packageManager
    val found = mutableListOf<ResolveInfo>()
    for (cat in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
        found += pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(cat), 0)
    }
    val labels = found
        .map { it.activityInfo.packageName to it.loadLabel(pm).toString().lowercase().replace(" ", "").replace("+", "") }
        .distinctBy { it.first }
    return KnownApps.mapNotNull { k ->
        labels.firstOrNull { (p, l) -> p in k.packages || k.labelKeys.any { keyMatch(l, it) } }
            ?.let { DetectedApp(k, it.first) }
    }
}

fun launchApp(ctx: Context, pkg: String) {
    val pm = ctx.packageManager
    val i = pm.getLeanbackLaunchIntentForPackage(pkg) ?: pm.getLaunchIntentForPackage(pkg)
    if (i != null) ctx.startActivity(i)
    else Toast.makeText(ctx, "Uygulama bulunamadı", Toast.LENGTH_SHORT).show()
}

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("cinemaxx", Context.MODE_PRIVATE)
    fun selected(): Set<String> = sp.getStringSet("apps", emptySet()) ?: emptySet()
    fun save(ids: Set<String>) = sp.edit().putStringSet("apps", ids).apply()
    fun extras(): List<Extra> = (sp.getStringSet("extras", emptySet()) ?: emptySet()).mapNotNull {
        val i = it.indexOf('|')
        if (i < 0) null else Extra(it.substring(i + 1), it.substring(0, i))
    }
    fun saveExtras(l: List<Extra>) = sp.edit().putStringSet("extras", l.map { it.pkg + "|" + it.label }.toSet()).apply()
}

data class Extra(val label: String, val pkg: String)

fun detectAllApps(ctx: Context, exclude: Set<String>): List<Extra> {
    val pm = ctx.packageManager
    val found = mutableListOf<ResolveInfo>()
    for (cat in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
        found += pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(cat), 0)
    }
    return found
        .map { Extra(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
        .distinctBy { it.pkg }
        .filter { it.pkg != ctx.packageName && it.pkg !in exclude }
        .sortedBy { it.label.lowercase() }
}
