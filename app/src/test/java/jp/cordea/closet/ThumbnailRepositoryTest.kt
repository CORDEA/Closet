package jp.cordea.closet

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import jp.cordea.closet.repository.ThumbnailRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ThumbnailRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val repository = ThumbnailRepository(context)

    @Test
    fun `delete removes a thumbnail saved by insert`() = runTest {
        val source = File(context.cacheDir, "source.jpg").apply { writeText("image") }

        val path = repository.insert(Uri.fromFile(source))
        assertThat(File(path).readText()).isEqualTo("image")

        repository.delete(path)
        assertThat(File(path).exists()).isFalse()
    }

    @Test
    fun `delete ignores files outside the files directory`() = runTest {
        val other = File(context.cacheDir, "other.jpg").apply { writeText("image") }

        repository.delete(other.absolutePath)
        repository.delete("")

        assertThat(other.exists()).isTrue()
    }

    @Test
    fun `insert fails and leaves no file when the image can't be read`() = runTest {
        val before = context.filesDir.list().orEmpty().toSet()

        val result = runCatching {
            repository.insert(Uri.fromFile(File(context.cacheDir, "missing.jpg")))
        }

        assertThat(result.isFailure).isTrue()
        assertThat(context.filesDir.list().orEmpty().toSet()).isEqualTo(before)
    }
}
