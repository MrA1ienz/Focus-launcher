// TimerViewModel.kt - Tab 3 state: presets from settings, selected preset, start action.

package dev.local.focuslauncher.ui.timer

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.local.focuslauncher.data.settings.SettingsRepository
import dev.local.focuslauncher.service.FocusTimerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class TimerViewModel(app: Application) : AndroidViewModel(app) {

    val presets: StateFlow<List<Int>> = SettingsRepository(app).settings
        .map { it.timerPresets }
        .stateIn(viewModelScope, SharingStarted.Eagerly, listOf(30, 45))

    private val _selectedMin = MutableStateFlow(0)
    val selected: StateFlow<Int> = _selectedMin

    val totalSec: Int get() = _selectedMin.value * 60

    fun select(minutes: Int) {
        _selectedMin.value = minutes
    }

    fun startSelected(context: Context) {
        if (totalSec <= 0) return
        FocusTimerService.start(context, totalSec)
    }
}
