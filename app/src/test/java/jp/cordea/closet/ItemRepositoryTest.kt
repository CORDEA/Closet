package jp.cordea.closet

import java.io.File
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import jp.cordea.closet.data.ItemType
import jp.cordea.closet.data.local.AppDatabase
import jp.cordea.closet.repository.ItemRepository
import jp.cordea.closet.repository.ThumbnailRepository
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ItemRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: ItemRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = ItemRepository(
            database.itemDao(),
            ThumbnailRepository(ApplicationProvider.getApplicationContext())
        )
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun `findBy with no type selected searches every type`() = runTest {
        repository.insert(testItem(id = "1", type = ItemType.TOPS, title = "linen shirt"))
        repository.insert(testItem(id = "2", type = ItemType.BAGS, title = "linen bag"))
        repository.insert(testItem(id = "3", type = ItemType.BAGS, title = "leather bag"))

        val result = repository.findBy("linen", emptySet(), emptySet())

        assertThat(result.map { it.id }).containsExactly("1", "2")
    }

    @Test
    fun `findBy filters by the selected types and tags`() = runTest {
        repository.insert(testItem(id = "1", type = ItemType.TOPS, tags = listOf("summer")))
        repository.insert(testItem(id = "2", type = ItemType.BAGS, tags = listOf("summer")))
        repository.insert(testItem(id = "3", type = ItemType.BAGS, tags = listOf("winter")))

        assertThat(repository.findBy("", setOf(ItemType.BAGS), emptySet()).map { it.id })
            .containsExactly("2", "3")
        assertThat(repository.findBy("", setOf(ItemType.BAGS), setOf("summer")).map { it.id })
            .containsExactly("2")
    }

    @Test
    fun `findBy matches percent and underscore literally`() = runTest {
        repository.insert(testItem(id = "1", title = "100% cotton"))
        repository.insert(testItem(id = "2", title = "1000 cotton"))
        repository.insert(testItem(id = "3", title = "a_b"))
        repository.insert(testItem(id = "4", title = "axb"))

        assertThat(repository.findBy("100%", emptySet(), emptySet()).map { it.id })
            .containsExactly("1")
        assertThat(repository.findBy("a_b", emptySet(), emptySet()).map { it.id })
            .containsExactly("3")
    }

    @Test
    fun `image paths are stored as file names and resolved to the files directory`() = runTest {
        val filesDir = ApplicationProvider.getApplicationContext<Context>().filesDir
        repository.insert(testItem(id = "1").copy(imagePath = File(filesDir, "abc").absolutePath))
        // Stored by an older version on another user profile, then restored from a backup.
        database.itemDao().insert(
            testItem(id = "2").copy(imagePath = "/data/user/10/jp.cordea.closet/files/xyz")
        )

        assertThat(database.itemDao().find("1").imagePath).isEqualTo("abc")
        assertThat(repository.find("1").imagePath).isEqualTo(File(filesDir, "abc").absolutePath)
        assertThat(repository.find("2").imagePath).isEqualTo(File(filesDir, "xyz").absolutePath)
        assertThat(repository.findAll().map { it.imagePath }).containsExactly(
            File(filesDir, "abc").absolutePath,
            File(filesDir, "xyz").absolutePath
        )
    }

    @Test
    fun `an item without an image keeps an empty path`() = runTest {
        repository.insert(testItem(id = "1"))

        assertThat(database.itemDao().find("1").imagePath).isEmpty()
        assertThat(repository.find("1").imagePath).isEmpty()
    }
}
