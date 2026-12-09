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
    fun setDockApps(pkgs: List<String>) = viewModelScope.launch { repo.setDockApps(pkgs) }
    fun toggleHidden(pkg: String, hidden: Boolean) = viewModelScope.launch {
        val cur = settings.value.hiddenApps.toMutableSet()
        if (hidden) cur.add(pkg) else cur.remove(pkg)
        repo.setHiddenApps(cur)
    }
    fun setLimitEnabled(on: Boolean) = viewModelScope.launch { repo.setLimitEnabled(on) }
    fun setLimitMinutes(m: List<Int>) = viewModelScope.launch { repo.setLimitMinutes(m) }
    fun setTimerPresets(m: List<Int>) = viewModelScope.launch { repo.setTimerPresets(m) }
    fun setBlocker(enabled: Boolean, startMin: Int, endMin: Int, message: String) =
        viewModelScope.launch { repo.setBlocker(enabled, startMin, endMin, message) }
}
