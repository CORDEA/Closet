package jp.cordea.closet

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import jp.cordea.closet.repository.SettingsRepository
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `dynamic color is off by default`() {
        val repository = SettingsRepository(context)

        assertThat(repository.useDynamicColor.value).isFalse()
    }

    @Test
    fun `dynamic color is persisted`() {
        SettingsRepository(context).setUseDynamicColor(true)

        val repository = SettingsRepository(context)
        assertThat(repository.useDynamicColor.value).isTrue()

        repository.setUseDynamicColor(false)
        assertThat(repository.useDynamicColor.value).isFalse()
        assertThat(SettingsRepository(context).useDynamicColor.value).isFalse()
    }
}
