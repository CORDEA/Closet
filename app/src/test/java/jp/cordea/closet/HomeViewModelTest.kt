package jp.cordea.closet

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import jp.cordea.closet.data.Item
import jp.cordea.closet.data.ItemType
import jp.cordea.closet.repository.ItemRepository
import jp.cordea.closet.repository.ItemTypeRepository
import jp.cordea.closet.repository.TagRepository
import jp.cordea.closet.ui.home.HomeItem
import jp.cordea.closet.ui.home.HomeUiState
import jp.cordea.closet.ui.home.HomeViewModel
import jp.cordea.closet.ui.home.LoadingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @MockK
    private lateinit var itemRepository: ItemRepository

    @MockK
    private lateinit var tagRepository: TagRepository

    @MockK
    private lateinit var itemTypeRepository: ItemTypeRepository

    @Before
    fun setUp() = MockKAnnotations.init(this)

    @Test
    fun init() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        val item1 = mockk<Item> {
            every { id } returns "1"
            every { title } returns "title1"
            every { imagePath } returns "image1"
            every { tags } returns listOf("tag1")
            every { type } returns ItemType.TOPS
        }
        val item2 = mockk<Item> {
            every { id } returns "2"
            every { title } returns "title2"
            every { imagePath } returns "image2"
            every { tags } returns listOf("tag2")
            every { type } returns ItemType.BAGS
        }
        coEvery { itemRepository.findAll() } returns listOf(item1, item2)

        val viewModel = HomeViewModel(itemRepository, itemTypeRepository, tagRepository)
        val results = mutableListOf<HomeUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        try {
            assertThat(results).hasSize(2)
            assertThat(results[0].state).isEqualTo(LoadingState.LOADING)
            assertThat(results[1].items).isEqualTo(
                listOf(
                    HomeItem("1", "title1", "image1", listOf("tag1"), ItemType.TOPS),
                    HomeItem("2", "title2", "image2", listOf("tag2"), ItemType.BAGS),
                )
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `error on init`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        coEvery { itemRepository.findAll() } throws IllegalArgumentException()

        val viewModel = HomeViewModel(itemRepository, itemTypeRepository, tagRepository)
        val results = mutableListOf<HomeUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        try {
            assertThat(results).hasSize(2)
            assertThat(results[0].state).isEqualTo(LoadingState.LOADING)
            assertThat(results[1].state).isEqualTo(LoadingState.FAILED)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `reload after an error`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        val item = mockk<Item> {
            every { id } returns "1"
            every { title } returns "title1"
            every { imagePath } returns "image1"
            every { tags } returns emptyList()
            every { type } returns ItemType.TOPS
        }
        coEvery { itemRepository.findAll() } throws IllegalArgumentException() andThen listOf(item)

        val viewModel = HomeViewModel(itemRepository, itemTypeRepository, tagRepository)
        val results = mutableListOf<HomeUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        try {
            assertThat(results.last().state).isEqualTo(LoadingState.FAILED)

            viewModel.onReload()

            assertThat(results.last().state).isEqualTo(LoadingState.LOADED)
            assertThat(results.last().items.map { it.id }).containsExactly("1")
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `reload refreshes the tags too`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        coEvery { itemRepository.findAll() } returns emptyList()
        coEvery { tagRepository.findAll() } returns listOf("summer") andThen listOf("summer", "linen")

        val viewModel = HomeViewModel(itemRepository, itemTypeRepository, tagRepository)
        val results = mutableListOf<HomeUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        try {
            assertThat(results.last().tags.keys).containsExactly("summer")

            viewModel.onAdded()

            assertThat(results.last().tags.keys).containsExactly("summer", "linen")
        } finally {
            Dispatchers.resetMain()
        }
    }
}
