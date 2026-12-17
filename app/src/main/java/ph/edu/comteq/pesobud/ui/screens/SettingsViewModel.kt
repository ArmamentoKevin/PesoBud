package ph.edu.comteq.pesobud.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ph.edu.comteq.pesobud.data.SettingsRepository
import ph.edu.comteq.pesobud.workers.ReminderScheduler

private data class SettingsRepoData(
    val userName: String,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int
)

private data class SettingsInputData(
    val inputText: String?,
    val error: String?,
    val isTimePickerOpen: Boolean
)

data class SettingsUiState(
    val nameInputText: String = "",
    val nameError: String? = null,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val isTimePickerOpen: Boolean = false,
    val appVersion: String = "1.0.0"
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    context: Context
) : ViewModel() {

    private val _nameInputText = MutableStateFlow<String?>(null)
    private val _nameError = MutableStateFlow<String?>(null)
    private val _isTimePickerOpen = MutableStateFlow(false)

    private val _saveEvent = MutableSharedFlow<Unit>()
    val saveEvent: SharedFlow<Unit> = _saveEvent.asSharedFlow()

    // Read app version dynamically from package manager
    private val appVersion: String = try {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        packageInfo.versionName ?: "1.0.0"
    } catch (e: Exception) {
        "1.0.0"
    }

    private val repoDataFlow = combine(
        settingsRepository.userName,
        settingsRepository.reminderEnabled,
        settingsRepository.reminderTimeHour,
        settingsRepository.reminderTimeMinute
    ) { name, enabled, hour, minute ->
        SettingsRepoData(name, enabled, hour, minute)
    }

    private val inputDataFlow = combine(
        _nameInputText,
        _nameError,
        _isTimePickerOpen
    ) { text, error, timePickerOpen ->
        SettingsInputData(text, error, timePickerOpen)
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        repoDataFlow,
        inputDataFlow
    ) { repo, input ->
        val displayInput = input.inputText ?: repo.userName
        SettingsUiState(
            nameInputText = displayInput,
            nameError = input.error,
            reminderEnabled = repo.reminderEnabled,
            reminderHour = repo.reminderHour,
            reminderMinute = repo.reminderMinute,
            isTimePickerOpen = input.isTimePickerOpen,
            appVersion = appVersion
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState(appVersion = appVersion)
    )

    fun onNameChange(newName: String) {
        _nameInputText.update { newName }
        _nameError.update { null }
    }

    fun onReminderEnabledChange(enabled: Boolean, context: Context) {
        settingsRepository.setReminderEnabled(enabled)
        if (enabled) {
            val hour = settingsRepository.reminderTimeHour.value
            val minute = settingsRepository.reminderTimeMinute.value
            ReminderScheduler.scheduleDailyReminder(context, hour, minute)
        } else {
            ReminderScheduler.cancelDailyReminder(context)
        }
    }

    fun onReminderTimeChange(hour: Int, minute: Int, context: Context) {
        settingsRepository.setReminderTime(hour, minute)
        if (settingsRepository.reminderEnabled.value) {
            ReminderScheduler.scheduleDailyReminder(context, hour, minute)
        }
    }

    fun setTimePickerOpen(isOpen: Boolean) {
        _isTimePickerOpen.update { isOpen }
    }

    fun sendTestReminder(context: Context) {
        ReminderScheduler.sendTestReminder(context)
    }

    fun saveSettings(onSuccess: () -> Unit) {
        val rawInput = _nameInputText.value
        val textToValidate = rawInput ?: settingsRepository.userName.value
        val trimmed = textToValidate.trim()

        if (trimmed.isBlank()) {
            _nameError.update { "Name is required" }
            return
        }

        if (trimmed.length > 20) {
            _nameError.update { "Name must be at most 20 characters" }
            return
        }

        settingsRepository.updateUserName(trimmed)
        viewModelScope.launch {
            _saveEvent.emit(Unit)
            onSuccess()
        }
    }
}

class SettingsViewModelFactory(
    private val settingsRepository: SettingsRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SettingsViewModel(settingsRepository, context) as T
    }
}
