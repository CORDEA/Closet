package jp.cordea.closet.repository

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThumbnailRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /**
     * Copies the image at [uri] into the app's files directory and returns its absolute path.
     * Throws if the image can't be read, so that no item points at a file that was never written.
     */
    suspend fun insert(uri: Uri): String = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, UUID.randomUUID().toString())
        val input = context.contentResolver.openInputStream(uri)
            ?: throw FileNotFoundException("Can't open $uri")
        try {
            input.use { file.outputStream().use { output -> it.copyTo(output) } }
        } catch (e: Exception) {
            file.delete()
            throw e
        }
        file.absolutePath
    }

    /**
     * The value stored in the database for a thumbnail path: the file name only.
     * An absolute path would break when the app's files directory moves,
     * e.g. when a backup is restored to another user profile.
     */
    fun toStoredPath(path: String): String = if (path.isBlank()) "" else File(path).name

    /**
     * The absolute path of a stored thumbnail in this app's files directory.
     * Also takes the absolute paths that older versions stored.
     */
    fun resolve(storedPath: String): String =
        if (storedPath.isBlank()) "" else File(context.filesDir, File(storedPath).name).absolutePath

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
