// SettingsRepository.kt - all persisted settings via Jetpack DataStore (Preferences).
// Keys: theme, dock apps, hidden apps, usage limit, timer presets, app blocker, widget.

package dev.local.focuslauncher.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "focus_settings")

data class Settings(
    val themeIndex: Int = 0,                       // 0 AMOLED / 1 Dark / 2 Light
    val styleIndex: Int = 0,                       // 0 = Old (only style for now)
    val dockApps: List<String> = emptyList(),      // exactly 4 package names
    val hiddenApps: Set<String> = emptySet(),      // hidden from search
    val limitEnabled: Boolean = true,              // usage-limit feature on/off
    val limitMinutes: List<Int> = listOf(5, 15, 30), // the 3 pop-up choices
    val waitMinutes: Int = 5,                      // FEATURE 1B: cooldown minutes after the limit
    val waitCustom: List<Int> = emptyList(),       // FEATURE 1B: custom wait choices (long-press to remove)
    val timerPresets: List<Int> = listOf(30, 45),  // focus timer preset minutes
    val blockerEnabled: Boolean = false,
    val blockerStartMin: Int = 22 * 60,            // minutes since midnight
    val blockerEndMin: Int = 23 * 60,              // end - start <= 12 h
    val blockerMessage: String = "Time to focus.",
    val widgetId: Int = 0,                         // picked AppWidget id (0 = none)
)

class SettingsRepository(private val context: Context) {

    private object K {
        val theme = intPreferencesKey("theme_index")
        val style = intPreferencesKey("style_index")
        val dock = stringSetPreferencesKey("dock_apps")
        val hidden = stringSetPreferencesKey("hidden_apps")
        val limitEnabled = intPreferencesKey("limit_enabled")
        val limit1 = intPreferencesKey("limit_minutes_1")
        val limit2 = intPreferencesKey("limit_minutes_2")
        val limit3 = intPreferencesKey("limit_minutes_3")
        val waitMinutes = intPreferencesKey("wait_minutes")   // FEATURE 1B: cooldown after the limit
        val waitCustom = stringPreferencesKey("wait_custom")  // comma-separated custom choices
        val presets = stringPreferencesKey("timer_presets")   // comma-separated minutes
        val blockerEnabled = intPreferencesKey("blocker_enabled")
        val blockerStart = intPreferencesKey("blocker_start_min")
        val blockerEnd = intPreferencesKey("blocker_end_min")
        val blockerMessage = stringPreferencesKey("blocker_message")
        val widgetId = intPreferencesKey("widget_id")
    }

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            themeIndex = p[K.theme] ?: 0,
            styleIndex = p[K.style] ?: 0,
            dockApps = (p[K.dock] ?: emptySet()).toList(),
            hiddenApps = p[K.hidden] ?: emptySet(),
            limitEnabled = (p[K.limitEnabled] ?: 1) == 1,
            limitMinutes = listOf(p[K.limit1] ?: 5, p[K.limit2] ?: 15, p[K.limit3] ?: 30),
            // Migration: a user who updates with no saved wait time keeps working with 5 min
            waitMinutes = p[K.waitMinutes] ?: 5,
            waitCustom = p[K.waitCustom]?.split(',')?.mapNotNull { it.trim().toIntOrNull() }
                ?.filter { it in 1..120 } ?: emptyList(),
            timerPresets = p[K.presets]?.split(',')?.mapNotNull { it.trim().toIntOrNull() }
                ?: listOf(30, 45),
            blockerEnabled = (p[K.blockerEnabled] ?: 0) == 1,
            blockerStartMin = p[K.blockerStart] ?: (22 * 60),
            blockerEndMin = p[K.blockerEnd] ?: (23 * 60),
            blockerMessage = p[K.blockerMessage] ?: "Time to focus.",
            widgetId = p[K.widgetId] ?: 0,
        )
    }

    suspend fun setTheme(index: Int) = context.dataStore.edit { it[K.theme] = index }

    suspend fun setStyle(index: Int) = context.dataStore.edit { it[K.style] = index }

    suspend fun setDockApps(pkgs: List<String>) =
        context.dataStore.edit { it[K.dock] = pkgs.toSet() }

    suspend fun setHiddenApps(pkgs: Set<String>) = context.dataStore.edit { it[K.hidden] = pkgs }

    suspend fun setLimitEnabled(enabled: Boolean) =
        context.dataStore.edit { it[K.limitEnabled] = if (enabled) 1 else 0 }

    suspend fun setLimitMinutes(minutes: List<Int>) = context.dataStore.edit {
        it[K.limit1] = minutes.getOrElse(0) { 5 }
        it[K.limit2] = minutes.getOrElse(1) { 15 }
        it[K.limit3] = minutes.getOrElse(2) { 30 }
    }

    // FEATURE 1B: the cooldown ("wait after limit") is its own setting
    suspend fun setWaitMinutes(minutes: Int) =
        context.dataStore.edit { it[K.waitMinutes] = minutes.coerceIn(1, 120) }

    /** Adds a custom wait choice (whole minutes, 1-120) if it is not there yet. */
    suspend fun addWaitCustom(minutes: Int) = context.dataStore.edit {
        if (minutes in 1..120) {
            val cur = it[K.waitCustom]?.split(',')?.mapNotNull { s -> s.trim().toIntOrNull() } ?: emptyList()
            it[K.waitCustom] = (cur + minutes).distinct().sorted().joinToString(",")
        }
    }

    /** Removes a custom wait choice (long-press). The fixed 2/5/10 choices are not removable. */
    suspend fun removeWaitCustom(minutes: Int) = context.dataStore.edit {
        val cur = it[K.waitCustom]?.split(',')?.mapNotNull { s -> s.trim().toIntOrNull() } ?: emptyList()
        it[K.waitCustom] = (cur - minutes).joinToString(",")
    }

    suspend fun setTimerPresets(minutes: List<Int>) =
        context.dataStore.edit { it[K.presets] = minutes.joinToString(",") }

    suspend fun setBlocker(enabled: Boolean, startMin: Int, endMin: Int, message: String) =
        context.dataStore.edit {
            it[K.blockerEnabled] = if (enabled) 1 else 0
            it[K.blockerStart] = startMin
            it[K.blockerEnd] = endMin
            it[K.blockerMessage] = message
        }

    suspend fun setBlockerEnabled(enabled: Boolean) =
        context.dataStore.edit { it[K.blockerEnabled] = if (enabled) 1 else 0 }

    suspend fun setWidgetId(id: Int) = context.dataStore.edit { it[K.widgetId] = id }

    /** Saves [newId] and returns the id that was saved before (0 = none), in one DataStore write. */
    suspend fun replaceWidgetId(newId: Int): Int {
        var previous = 0
        context.dataStore.edit {
            previous = it[K.widgetId] ?: 0
            it[K.widgetId] = newId
        }
        return previous
    }

    /** Clears the saved widget id (0) and returns the id that was saved before. */
    suspend fun clearWidgetId(): Int = replaceWidgetId(0)

    /** Clears the saved widget id only if it is still [deadId]; returns the cleared id, or 0 if nothing was cleared. */
    suspend fun clearWidgetIdIfDead(deadId: Int): Int {
        var cleared = 0
        context.dataStore.edit {
            val saved = it[K.widgetId] ?: 0
            if (dev.local.focuslauncher.widget.WidgetIds.shouldClearDead(saved, deadId)) {
                it[K.widgetId] = 0
                cleared = saved
            }
        }
        return cleared
    }

    /** The saved widget id right now (0 = none). */
    suspend fun currentWidgetId(): Int = context.dataStore.data.first()[K.widgetId] ?: 0
}
