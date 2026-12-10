@file:JvmName("ExteraConfig")

package com.exteragram.messenger

import android.content.Context
import android.content.SharedPreferences
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.bradargram.BradarConfig
import kotlin.math.roundToInt
import kotlin.reflect.KProperty

const val PLACEHOLDERS = "exteraGramPlaceholders"

enum class TabIconsMode(val prefId: Int) {
    ICONS_AND_TITLES(0),
    TITLES_ONLY(1),
    ICONS_ONLY(2)
}

val preferences: SharedPreferences by lazy {
    ApplicationLoader.applicationContext.getSharedPreferences("exteraconfig", Context.MODE_PRIVATE)
}

val editor: SharedPreferences.Editor
    get() = preferences.edit()

private class BoolPref(private val default: Boolean, private val keyOverride: String? = null) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): Boolean =
        preferences.getBoolean(keyOverride ?: property.name, default)
    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: Boolean) {
        preferences.edit().putBoolean(keyOverride ?: property.name, value).apply()
    }
}

private class IntPref(private val default: Int) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): Int =
        preferences.getInt(property.name, default)
    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: Int) {
        preferences.edit().putInt(property.name, value).apply()
    }
}

private class LongPref(private val default: Long) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): Long =
        preferences.getLong(property.name, default)
    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: Long) {
        preferences.edit().putLong(property.name, value).apply()
    }
}

private class StringPref(private val default: String) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): String =
        preferences.getString(property.name, default) ?: default
    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: String) {
        preferences.edit().putString(property.name, value).apply()
    }
}

private class StringSetPref(private val default: Set<String>) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): Set<String> =
        preferences.getStringSet(property.name, default) ?: default
    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: Set<String>) {
        preferences.edit().putStringSet(property.name, value).apply()
    }
}

var translationProvider by IntPref(0)
var squareFab by BoolPref(true)
var sectionsSeparatedHeaders by BoolPref(false)
var titleText by IntPref(0)
var newChatHeaderStyle by BoolPref(false)
var updateScheduleTimestamp by LongPref(0L)
var sdkUpdateScheduleTimestamp by LongPref(0L)
var targetLang by StringPref("app")

var pluginsEngine by BoolPref(true)
var pluginsDevMode by BoolPref(false)
var pluginsSafeMode by BoolPref(false)
var pluginsCompactView by BoolPref(false)
var pluginsPySdkAutoUpdate by BoolPref(false)
var pluginsPySdkBetaVersions by BoolPref(false)
var pluginsDisableArtOpts by BoolPref(false)
var pluginsUnknownSources by BoolPref(false)
var pluginsStaticAnalysis by BoolPref(true)
var pinnedPlugins by StringSetPref(emptySet())

@JvmOverloads
fun getAvatarCorners(size: Float, px: Boolean = false, forum: Boolean = false): Int {
    val ratio = BradarConfig.getAvatarRoundRadiusDp() / 28f
    val dpVal = (size * 0.5f * ratio).roundToInt()
    return if (px) AndroidUtilities.dp(dpVal.toFloat()) else dpVal
}

fun getSectionRadiusDp(): Int = 16

fun getApiBotInfo(): android.util.Pair<Long, String> = android.util.Pair(0L, "")
