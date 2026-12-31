package jp.cordea.closet.ui.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import jp.cordea.closet.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    val useDynamicColor: StateFlow<Boolean> = settingsRepository.useDynamicColor

    fun onDynamicColorChanged(value: Boolean) {
        settingsRepository.setUseDynamicColor(value)
    }
}
