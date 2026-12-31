package jp.cordea.closet

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import jp.cordea.closet.data.ItemType
import jp.cordea.closet.data.local.AppDatabase
import jp.cordea.closet.repository.ItemRepository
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
        repository = ItemRepository(database.itemDao())
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun `findBy with no type selected searches every type`() = runTest {
        repository.insert(testItem(id = "1", type = ItemType.TOPS, title = "linen shirt"))
        repository.insert(testItem(id = "2", type = ItemType.BAGS, title = "linen bag"))
        repository.insert(testItem(id = "3", type = ItemType.BAGS, title = "leather bag"))

        val result = repository.findBy("%linen%", emptySet(), emptySet())

        assertThat(result.map { it.id }).containsExactly("1", "2")
    }

    @Test
    fun `findBy filters by the selected types and tags`() = runTest {
        repository.insert(testItem(id = "1", type = ItemType.TOPS, tags = listOf("summer")))
        repository.insert(testItem(id = "2", type = ItemType.BAGS, tags = listOf("summer")))
        repository.insert(testItem(id = "3", type = ItemType.BAGS, tags = listOf("winter")))

        assertThat(repository.findBy("%%", setOf(ItemType.BAGS), emptySet()).map { it.id })
            .containsExactly("2", "3")
        assertThat(repository.findBy("%%", setOf(ItemType.BAGS), setOf("summer")).map { it.id })
            .containsExactly("2")
    }
}
