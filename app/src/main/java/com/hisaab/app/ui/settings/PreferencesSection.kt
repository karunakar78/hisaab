package com.hisaab.app.ui.settings

import android.app.KeyguardManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.hisaab.app.R
import com.hisaab.app.data.repository.SettingsRepository
import com.hisaab.app.data.repository.ThemeChoice
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PreferencesViewModel @Inject constructor(
    private val repository: SettingsRepository,
) : ViewModel() {
    val settings = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setTheme(theme: ThemeChoice) {
        viewModelScope.launch { repository.setTheme(theme) }
    }

    fun setLock(enabled: Boolean) {
        viewModelScope.launch { repository.setLock(enabled) }
    }
}

@Composable
fun PreferencesSection(viewModel: PreferencesViewModel = hiltViewModel()) {
    val loaded by viewModel.settings.collectAsStateWithLifecycle()
    val settings = loaded ?: return
    val secure = LocalContext.current.getSystemService(KeyguardManager::class.java).isDeviceSecure

    Column {
        Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                ThemeChoice.SYSTEM to R.string.theme_system,
                ThemeChoice.LIGHT to R.string.theme_light,
                ThemeChoice.DARK to R.string.theme_dark,
            ).forEach { (choice, label) ->
                FilterChip(
                    selected = settings.theme == choice,
                    onClick = { viewModel.setTheme(choice) },
                    label = { Text(stringResource(label)) },
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.app_lock), Modifier.weight(1f))
            Switch(checked = settings.lock, onCheckedChange = viewModel::setLock, enabled = secure)
        }
        if (!secure) Text(stringResource(R.string.need_screen_lock))
    }
}
