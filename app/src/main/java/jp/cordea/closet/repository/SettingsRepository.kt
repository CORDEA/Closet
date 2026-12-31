package jp.cordea.closet.repository

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App preferences. Stored in SharedPreferences, not in the Room database.
 */
@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences = context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    private val _useDynamicColor =
        MutableStateFlow(preferences.getBoolean(KEY_USE_DYNAMIC_COLOR, false))

    /** Whether to use the device's (Material You) colors instead of the Closet palette. */
    val useDynamicColor: StateFlow<Boolean> = _useDynamicColor.asStateFlow()

    fun setUseDynamicColor(value: Boolean) {
        preferences.edit { putBoolean(KEY_USE_DYNAMIC_COLOR, value) }
        _useDynamicColor.value = value
    }

    private companion object {
        const val NAME = "settings"
        const val KEY_USE_DYNAMIC_COLOR = "use_dynamic_color"
    }
}
