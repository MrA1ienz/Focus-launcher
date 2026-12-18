// SettingsViewModel.kt - exposes persisted Settings as StateFlow, with setters used by settings screens.

package dev.local.focuslauncher.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.local.focuslauncher.data.settings.Settings
import dev.local.focuslauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SettingsRepository(app)

    val settings: StateFlow<Settings> = repo.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    fun setTheme(i: Int) = viewModelScope.launch { repo.setTheme(i) }
    fun setStyle(i: Int) = viewModelScope.launch { repo.setStyle(i) }
    fun setDockApps(pkgs: List<String>) = viewModelScope.launch { repo.setDockApps(pkgs) }
    fun toggleHidden(pkg: String, hidden: Boolean) = viewModelScope.launch {
        val cur = settings.value.hiddenApps.toMutableSet()
        if (hidden) cur.add(pkg) else cur.remove(pkg)
        repo.setHiddenApps(cur)
    }
    fun setLimitEnabled(on: Boolean) = viewModelScope.launch { repo.setLimitEnabled(on) }
    fun setLimitMinutes(m: List<Int>) = viewModelScope.launch { repo.setLimitMinutes(m) }
    // FEATURE 1B: separate wait time (cooldown) after the limit
    fun setWaitMinutes(m: Int) = viewModelScope.launch { repo.setWaitMinutes(m) }
    fun addWaitCustom(m: Int) = viewModelScope.launch { repo.addWaitCustom(m) }
    fun removeWaitCustom(m: Int) = viewModelScope.launch { repo.removeWaitCustom(m) }
    fun setTimerPresets(m: List<Int>) = viewModelScope.launch { repo.setTimerPresets(m) }
    fun setBlocker(enabled: Boolean, startMin: Int, endMin: Int, message: String) =
        viewModelScope.launch { repo.setBlocker(enabled, startMin, endMin, message) }

    /**
     * The ONLY way blocker settings are saved (review fix 4): write to DataStore
     * (suspend — waits for the write to finish), and only then re-schedule the
     * block alarms. Calling BlockScheduler.schedule() straight after an async
     * write read the OLD settings (race) and scheduled the wrong times.
     */
    /** Switch the blocker OFF without touching (possibly invalid, unsaved) start/end/message. */
    fun disableBlockerAndSchedule() = viewModelScope.launch {
        repo.setBlockerEnabled(false)
        dev.local.focuslauncher.blocker.BlockScheduler.schedule(getApplication())
    }

    fun saveBlockerAndSchedule(enabled: Boolean, startMin: Int, endMin: Int, message: String) =
        viewModelScope.launch {
            repo.setBlocker(enabled, startMin, endMin, message)
            dev.local.focuslauncher.blocker.BlockScheduler.schedule(getApplication())
        }
}
