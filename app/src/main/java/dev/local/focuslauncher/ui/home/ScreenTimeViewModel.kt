// ScreenTimeViewModel.kt - Tab 1 screen-time data: today's total, refreshed every minute,
// plus a per-app breakdown for the tap pop-up (docs/ui/L08).

package dev.local.focuslauncher.ui.home

import android.app.Application
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.local.focuslauncher.data.apps.AppRepository
import dev.local.focuslauncher.data.usage.DayUsage
import dev.local.focuslauncher.data.usage.UsageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ScreenTimeViewModel(app: Application) : AndroidViewModel(app) {

    val hasPermission = MutableStateFlow(false)
    val usage = MutableStateFlow(DayUsage(0, emptyMap()))
    /** label by package, for the breakdown list */
    val labels = MutableStateFlow<Map<String, String>>(emptyMap())

    init {
        refresh()
        // refresh every minute while the launcher is alive
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(60_000)
                refresh()
            }
        }
    }

    fun refresh() {
        val app = getApplication<Application>()
        // usage query + app list are heavy: keep them off the main thread
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val has = UsageRepository.hasUsageAccess(app)
            hasPermission.value = has
            if (!has) return@launch
            usage.value = UsageRepository.todayUsage(app)
            labels.value = AppRepository.loadLaunchableApps(app)
                .associate { it.packageName to it.label } +
                mapOf("dev.local.focuslauncher" to "FocusLauncher")
        }
    }

    /** Top apps sorted by use, descending. */
    fun breakdown(): List<Pair<String, Long>> =
        usage.value.perAppMs.entries
            // only apps with a launcher entry (and a real name) are shown: this hides
            // permissioncontroller, intelligence, gms, android... that the user never opens
            .filter { labels.value.containsKey(it.key) }
            .sortedByDescending { it.value }.map { it.key to it.value }

    /** Guide the owner to the system Usage access screen. */
    fun openUsageAccessSettings() {
        val i = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(i)
    }

    private val app: Application get() = getApplication()
}
