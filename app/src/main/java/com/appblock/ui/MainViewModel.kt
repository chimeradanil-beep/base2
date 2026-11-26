package com.appblock.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.appblock.data.BlockStore
import com.appblock.util.SystemSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppItem(val pkg: String, val label: String)

data class UiState(
    val blockingEnabled: Boolean = true,
    val serviceEnabled: Boolean = false,
    val batteryOk: Boolean = false,
    val apps: List<AppItem> = emptyList(),
    val blocked: Set<String> = emptySet(),
    val query: String = "",
    val loading: Boolean = true,
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refresh()
        loadApps()
    }

    fun refresh() {
        val c = getApplication<Application>()
        _state.update {
            it.copy(
                blockingEnabled = BlockStore.isEnabled(c),
                serviceEnabled = SystemSettings.isAccessibilityEnabled(c),
                batteryOk = SystemSettings.isIgnoringBatteryOptimizations(c),
                blocked = BlockStore.blocked(c),
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun loadApps() {
        val c = getApplication<Application>()
        viewModelScope.launch(Dispatchers.Default) {
            val pm = c.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val list = pm.queryIntentActivities(intent, 0)
                .map { AppItem(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
                .distinctBy { it.pkg }
                // Себя и системные настройки не блокируем, чтобы не потерять доступ к управлению.
                .filter { it.pkg != c.packageName && it.pkg != "com.android.settings" }
                .sortedBy { it.label.lowercase() }
            _state.update { it.copy(apps = list, loading = false) }
        }
    }

    fun setBlockingEnabled(value: Boolean) {
        BlockStore.setEnabled(getApplication(), value)
        _state.update { it.copy(blockingEnabled = value) }
    }

    fun setAppBlocked(pkg: String, value: Boolean) {
        BlockStore.setBlocked(getApplication(), pkg, value)
        _state.update { s ->
            s.copy(blocked = if (value) s.blocked + pkg else s.blocked - pkg)
        }
    }

    fun setQuery(q: String) = _state.update { it.copy(query = q) }
}
