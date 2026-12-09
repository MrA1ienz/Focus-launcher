// HomeViewModel.kt - state for Tab 1: live clock/date and the 4 dock apps.

package dev.local.focuslauncher.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.local.focuslauncher.data.apps.AppInfo
import dev.local.focuslauncher.data.apps.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val _now = MutableStateFlow(java.time.LocalDateTime.now())
    val now: StateFlow<java.time.LocalDateTime> = _now

    private val _dockApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val dockApps: StateFlow<List<AppInfo>> = _dockApps

    init {
        // Live clock: tick once per second
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(1000)
                _now.value = java.time.LocalDateTime.now()
            }
        }
        loadDock()
    }

    // Phase 4.4: the 4 dock apps come from settings; before they are chosen the
    // defaults are the Phone / Messages / Browser / Camera, or the first installed apps.
    private fun loadDock() {
        viewModelScope.launch {
            dev.local.focuslauncher.data.settings.SettingsRepository(getApplication())
                .settings.collect { s -> applyDock(s.dockApps) }
        }
    }

    private suspend fun applyDock(dockPkgs: List<String>) {
        val apps = AppRepository.loadLaunchableApps(getApplication())
        val preferred = if (dockPkgs.size == 4) dockPkgs else listOf(
            "com.samsung.android.dialer",       // Phone
            "com.samsung.android.messaging",    // Messages
            "com.android.chrome",               // Browser
            "com.samsung.android.app.camera",   // Camera
        )
        val chosen = preferred.mapNotNull { p -> apps.firstOrNull { it.packageName == p } }
            .toMutableList()
        for (a in apps) {
            if (chosen.size >= 4) break
            if (chosen.none { it.packageName == a.packageName }) chosen.add(a)
        }
        _dockApps.value = chosen.take(4)
    }
}
