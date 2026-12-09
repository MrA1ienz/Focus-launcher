// SearchViewModel.kt - loads all launchable apps and filters them live for Tab 2.

package dev.local.focuslauncher.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.local.focuslauncher.data.apps.AppInfo
import dev.local.focuslauncher.data.apps.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel(app: Application) : AndroidViewModel(app) {

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _hidden = MutableStateFlow<Set<String>>(emptySet())

    /** Filtered results; the first entry is the highlighted one. */
    private val _results = MutableStateFlow<List<AppInfo>>(emptyList())
    val results: StateFlow<List<AppInfo>> = _results

    init {
        viewModelScope.launch {
            // Phase 4.5: apps hidden in settings never appear
            dev.local.focuslauncher.data.settings.SettingsRepository(getApplication())
                .settings.collect { s ->
                    _hidden.value = s.hiddenApps
                    _allApps.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        AppRepository.loadLaunchableApps(getApplication())
                            .filter { it.packageName !in s.hiddenApps }
                    }
                }
        }
        // Live filtering on every keystroke
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(_allApps, _query, _hidden) { apps, q, hidden ->
                if (q.isBlank()) emptyList()
                else apps.filter { it.label.contains(q, ignoreCase = true) && it.packageName !in hidden }
            }.collect { _results.value = it }
        }
    }

    fun setQuery(q: String) { _query.value = q }

    /** Opens the first (highlighted) result, e.g. on keyboard Enter. */
    fun firstResult(): AppInfo? = _results.value.firstOrNull()

    /** Minutes left in this app's cooldown (0 = not blocked); checked off the main thread. */
    fun cooldownLeft(pkg: String, onResult: (Int) -> Unit) {
        viewModelScope.launch {
            val ms = dev.local.focuslauncher.blocker.LimitController.cooldownLeftMillis(getApplication(), pkg)
            onResult(((ms + 59_999) / 60_000).toInt())
        }
    }
}
