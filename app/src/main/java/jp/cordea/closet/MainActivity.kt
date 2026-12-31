package jp.cordea.closet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dagger.hilt.android.AndroidEntryPoint
import jp.cordea.closet.repository.SettingsRepository
import jp.cordea.closet.ui.ClosetApp
import jp.cordea.closet.ui.theme.ClosetTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val useDynamicColor by settingsRepository.useDynamicColor.collectAsState()
            ClosetTheme(dynamicColor = useDynamicColor) {
                ClosetApp()
            }
        }
    }
}
