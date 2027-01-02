package com.hisaab.app.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.hisaab.app.R
import com.hisaab.app.data.repository.BackupRepository
import com.hisaab.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val repository: BackupRepository,
    preferences: SettingsRepository,
) : ViewModel() {
    val settings = preferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    var message by mutableStateOf<Int?>(null)
        private set
    var busy by mutableStateOf(false)
        private set

    fun backup(uri: Uri) = run(R.string.backup_done) { repository.backup(uri) }

    fun restore(uri: Uri) = run(R.string.restore_done) { repository.restore(uri) }

    fun export(uri: Uri) = run(R.string.export_done) { repository.exportCsv(uri) }

    private fun run(success: Int, action: suspend () -> Unit) {
        busy = true
        message = null
        viewModelScope.launch {
            message = try {
                action()
                success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                R.string.file_failed
            }
            busy = false
        }
    }
}

@Composable
fun BackupSection(viewModel: BackupViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var warning by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf<Uri?>(null) }

    val create = rememberLauncherForActivityResult(CreateDocument("application/json")) {
        it?.let(viewModel::backup)
    }
    val open = rememberLauncherForActivityResult(OpenDocument()) { chosen = it }
    val csv = rememberLauncherForActivityResult(CreateDocument("text/csv")) {
        it?.let(viewModel::export)
    }

    Column {
        Text(stringResource(R.string.data_title), style = MaterialTheme.typography.titleMedium)
        val last = settings?.lastBackup?.let {
            LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("d MMM yyyy"))
        } ?: stringResource(R.string.never)
        Text(stringResource(R.string.last_backup, last))
        TextButton({ warning = true }, enabled = !viewModel.busy) {
            Text(stringResource(R.string.back_up))
        }
        TextButton({ open.launch(arrayOf("*/*")) }, enabled = !viewModel.busy) {
            Text(stringResource(R.string.restore))
        }
        TextButton({ csv.launch("hisaab-${LocalDate.now()}.csv") }, enabled = !viewModel.busy) {
            Text(stringResource(R.string.export_csv))
        }
        viewModel.message?.let { Text(stringResource(it)) }
    }

    if (warning) {
        Confirm(R.string.back_up, R.string.backup_warning, { warning = false }) {
            create.launch("hisaab-backup-${LocalDate.now()}.json")
        }
    }
    chosen?.let { uri ->
        Confirm(R.string.restore, R.string.restore_warning, { chosen = null }) {
            viewModel.restore(uri)
        }
    }
}

@Composable
private fun Confirm(title: Int, message: Int, onClose: () -> Unit, onOk: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(title)) },
        text = { Text(stringResource(message)) },
        confirmButton = {
            TextButton({ onClose(); onOk() }) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = { TextButton(onClose) { Text(stringResource(R.string.cancel)) } },
    )
}
