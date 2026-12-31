package jp.cordea.closet.repository

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThumbnailRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /** Copies the image at [uri] into the app's files directory and returns its absolute path. */
    suspend fun insert(uri: Uri): String = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        context.contentResolver.openInputStream(uri)?.use { input ->
            context.openFileOutput(id, Context.MODE_PRIVATE)
                .use { output ->
                    input.copyTo(output)
                }
        }
        File(context.filesDir, id).absolutePath
    }

    /**
     * Deletes a thumbnail saved by [insert]. [path] is the absolute path [insert] returned;
     * Context.deleteFile can't be used here, as it takes a bare file name and throws on a path.
     * Paths outside the app's files directory are ignored.
     */
    suspend fun delete(path: String) {
        if (path.isBlank()) return
        withContext(Dispatchers.IO) {
            val file = File(path)
            if (file.parentFile?.canonicalFile == context.filesDir.canonicalFile) {
                file.delete()
            }
        }
    }
}
