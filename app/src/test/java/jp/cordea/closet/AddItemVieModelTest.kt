package jp.cordea.closet

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.slot
import jp.cordea.closet.data.Item
import jp.cordea.closet.data.ItemAttribute
import jp.cordea.closet.data.ItemType
import jp.cordea.closet.data.MeasurementUnit
import jp.cordea.closet.repository.ItemRepository
import jp.cordea.closet.repository.ThumbnailRepository
import jp.cordea.closet.ui.add_item.AddItemUiState
import jp.cordea.closet.ui.add_item.AddItemViewModel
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
import java.util.Date

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class AddItemVieModelTest {
    @MockK
    private lateinit var savedStateHandle: SavedStateHandle

    @MockK
    private lateinit var itemRepository: ItemRepository

    @MockK
    private lateinit var thumbnailRepository: ThumbnailRepository

    @Before
    fun setUp() = MockKAnnotations.init(this)

    @Test
    fun `init with type`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns "TOPS"
        every { savedStateHandle.get<String>("id") } returns ""

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        val results = mutableListOf<AddItemUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        try {
            assertThat(results).hasSize(2)
            assertThat(results[0]).isEqualTo(AddItemUiState.Loading)
            assertThat(results[1]).isEqualTo(AddItemUiState.Loaded(type = ItemType.TOPS))
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `init with ID`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns ""
        every { savedStateHandle.get<String>("id") } returns "1"
        val item = mockk<Item> {
            every { type } returns ItemType.TOPS
            every { id } returns "1"
            every { title } returns "title"
            every { description } returns "description"
            every { imagePath } returns "image"
            every { size } returns "size"
            every { material } returns "material"
            every { tags } returns listOf("tag")
            every { unit } returns MeasurementUnit.INCH
            every { bust } returns 1.1f
            every { length } returns 2f
            every { sleeveLength } returns 3f
            every { shoulderWidth } returns 4f
            every { neckSize } returns 5f
            every { asEditableMap() } answers { callOriginal() }
        }
        coEvery { itemRepository.find("1") } returns item

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        val results = mutableListOf<AddItemUiState>()
        backgroundScope.launch(testDispatcher) {
            viewModel.state.toList(results)
        }

        try {
            assertThat(results).hasSize(2)
            assertThat(results[0]).isEqualTo(AddItemUiState.Loading)
            assertThat(results[1]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.TOPS,
                    imagePath = "image",
                    values = mapOf(
                        ItemAttribute.TITLE to "title",
                        ItemAttribute.DESCRIPTION to "description",
                        ItemAttribute.MATERIAL to "material",
                        ItemAttribute.SIZE to "size",
                        ItemAttribute.BUST to "1.1",
                        ItemAttribute.LENGTH to "2",
                        ItemAttribute.HEIGHT to "",
                        ItemAttribute.WIDTH to "",
                        ItemAttribute.DEPTH to "",
                        ItemAttribute.WAIST to "",
                        ItemAttribute.HIP to "",
                        ItemAttribute.SLEEVE_LENGTH to "3",
                        ItemAttribute.SHOULDER_WIDTH to "4",
                        ItemAttribute.NECK_SIZE to "5",
                        ItemAttribute.INSEAM to "",
                        ItemAttribute.RISE to "",
                        ItemAttribute.LEG_OPENING to "",
                        ItemAttribute.KNEE to "",
                        ItemAttribute.THIGH to "",
                        ItemAttribute.HEAD_CIRCUMFERENCE to ""
                    ),
                    tags = listOf("tag"),
                    unit = MeasurementUnit.INCH
                )
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun onTextChanged() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns "OUTERWEAR"
        every { savedStateHandle.get<String>("id") } returns ""

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        val results = mutableListOf<AddItemUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        viewModel.onTextChanged(ItemAttribute.MATERIAL, "material")
        viewModel.onTextChanged(ItemAttribute.SLEEVE_LENGTH, "1.1")
        viewModel.onTextChanged(ItemAttribute.KNEE, "2")
        viewModel.onTextChanged(ItemAttribute.SIZE, "size")

        try {
            assertThat(results).hasSize(6)
            assertThat(results[0]).isEqualTo(AddItemUiState.Loading)
            assertThat(results[1]).isEqualTo(AddItemUiState.Loaded(type = ItemType.OUTERWEAR))
            assertThat(results[2]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.OUTERWEAR,
                    values = mapOf(
                        ItemAttribute.MATERIAL to "material",
                    )
                )
            )
            assertThat(results[3]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.OUTERWEAR,
                    values = mapOf(
                        ItemAttribute.MATERIAL to "material",
                        ItemAttribute.SLEEVE_LENGTH to "1.1",
                    )
                )
            )
            assertThat(results[4]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.OUTERWEAR,
                    values = mapOf(
                        ItemAttribute.MATERIAL to "material",
                        ItemAttribute.SLEEVE_LENGTH to "1.1",
                        ItemAttribute.KNEE to "2"
                    )
                )
            )
            assertThat(results[5]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.OUTERWEAR,
                    values = mapOf(
                        ItemAttribute.MATERIAL to "material",
                        ItemAttribute.SIZE to "size",
                        ItemAttribute.SLEEVE_LENGTH to "1.1",
                        ItemAttribute.KNEE to "2"
                    )
                )
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `add an item but get a title error`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns "OUTERWEAR"
        every { savedStateHandle.get<String>("id") } returns ""

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        val results = mutableListOf<AddItemUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        viewModel.onAddClicked()

        try {
            assertThat(results[2]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.OUTERWEAR,
                    hasTitleError = true
                )
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `add an item but get a thumbnail error when adding`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns "OUTERWEAR"
        every { savedStateHandle.get<String>("id") } returns ""
        coEvery {
            thumbnailRepository.insert(Uri.parse("https://example.com"))
        } throws IllegalArgumentException()

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        val results = mutableListOf<AddItemUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        viewModel.onTextChanged(ItemAttribute.TITLE, "title")
        viewModel.onImageSelected(Uri.parse("https://example.com"))
        viewModel.onAddClicked()

        try {
            assertThat(results[2]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.OUTERWEAR,
                    values = mapOf(
                        ItemAttribute.TITLE to "title"
                    )
                )
            )
            assertThat(results[3]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.OUTERWEAR,
                    imagePath = "https://example.com",
                    values = mapOf(
                        ItemAttribute.TITLE to "title"
                    )
                )
            )
            assertThat(results[4]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.OUTERWEAR,
                    imagePath = "https://example.com",
                    values = mapOf(
                        ItemAttribute.TITLE to "title"
                    ),
                    hasAddingError = true
                )
            )

            coVerify(exactly = 0) { thumbnailRepository.delete(any()) }
        } finally {
            Dispatchers.resetMain()
        }
    }


    @Test
    fun `add an item but get a thumbnail error when deleting`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns ""
        every { savedStateHandle.get<String>("id") } returns "1"
        val item = mockk<Item> {
            every { type } returns ItemType.TOPS
            every { id } returns "1"
            every { imagePath } returns "path"
            every { tags } returns emptyList()
            every { unit } returns MeasurementUnit.INCH
            every { createdAt } returns Date(1000000)
            every { asEditableMap() } answers { callOriginal() }
        }
        coEvery { itemRepository.find("1") } returns item
        coEvery {
            thumbnailRepository.insert(Uri.parse("https://example.com"))
        } returns "new"
        coEvery {
            thumbnailRepository.delete("path")
        } throws IllegalArgumentException()
        // The old photo is deleted only after the item is saved.
        coEvery { itemRepository.update(any()) } returns Unit

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        val results = mutableListOf<AddItemUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        viewModel.onTextChanged(ItemAttribute.TITLE, "title")
        viewModel.onImageSelected(Uri.parse("https://example.com"))
        viewModel.onAddClicked()

        try {
            assertThat(results).hasSize(5)

            coVerify(exactly = 1) { thumbnailRepository.delete("path") }

            val slot = slot<Item>()
            coVerify(exactly = 1) { itemRepository.update(capture(slot)) }
            val captured = slot.captured
            assertThat(captured.id).isEqualTo("1")
            assertThat(captured.title).isEqualTo("title")
            assertThat(captured.imagePath).isEqualTo("new")
            assertThat(captured.createdAt).isEqualTo(Date(1000000))
            assertThat(captured.unit).isEqualTo(MeasurementUnit.INCH)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `add an item in inches`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns "TOPS"
        every { savedStateHandle.get<String>("id") } returns ""
        coEvery { itemRepository.insert(any()) } returns Unit

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        val results = mutableListOf<AddItemUiState>()
        backgroundScope.launch(testDispatcher) { viewModel.state.toList(results) }

        viewModel.onTextChanged(ItemAttribute.TITLE, "title")
        viewModel.onTextChanged(ItemAttribute.BUST, "21")
        viewModel.onUnitSelected(MeasurementUnit.INCH)
        viewModel.onAddClicked()

        try {
            assertThat(results[4]).isEqualTo(
                AddItemUiState.Loaded(
                    type = ItemType.TOPS,
                    values = mapOf(
                        ItemAttribute.TITLE to "title",
                        ItemAttribute.BUST to "21"
                    ),
                    unit = MeasurementUnit.INCH
                )
            )

            val slot = slot<Item>()
            coVerify(exactly = 1) { itemRepository.insert(capture(slot)) }
            // Values are kept as entered, not converted.
            assertThat(slot.captured.bust).isEqualTo(21f)
            assertThat(slot.captured.unit).isEqualTo(MeasurementUnit.INCH)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `tapping save twice adds the item once`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns "TOPS"
        every { savedStateHandle.get<String>("id") } returns ""
        coEvery { itemRepository.insert(any()) } returns Unit

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        viewModel.onTextChanged(ItemAttribute.TITLE, "title")
        viewModel.onAddClicked()
        viewModel.onAddClicked()

        try {
            coVerify(exactly = 1) { itemRepository.insert(any()) }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `save can be retried after a failure`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns "TOPS"
        every { savedStateHandle.get<String>("id") } returns ""
        coEvery { itemRepository.insert(any()) } throws IllegalStateException() andThen Unit

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        viewModel.onTextChanged(ItemAttribute.TITLE, "title")
        viewModel.onAddClicked()
        viewModel.onAddClicked()

        try {
            coVerify(exactly = 2) { itemRepository.insert(any()) }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `a comma is taken as the decimal separator`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns "TOPS"
        every { savedStateHandle.get<String>("id") } returns ""
        coEvery { itemRepository.insert(any()) } returns Unit

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        viewModel.onTextChanged(ItemAttribute.TITLE, "title")
        viewModel.onTextChanged(ItemAttribute.BUST, "12,")
        viewModel.onTextChanged(ItemAttribute.BUST, "12,5")
        viewModel.onAddClicked()

        try {
            val state = viewModel.state.value as AddItemUiState.Loaded
            assertThat(state.values[ItemAttribute.BUST]).isEqualTo("12.5")
            val slot = slot<Item>()
            coVerify(exactly = 1) { itemRepository.insert(capture(slot)) }
            assertThat(slot.captured.bust).isEqualTo(12.5f)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `a failed save keeps the old photo and deletes the new copy`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns ""
        every { savedStateHandle.get<String>("id") } returns "1"
        coEvery { itemRepository.find("1") } returns testItem(id = "1").copy(imagePath = "old")
        coEvery { itemRepository.update(any()) } throws IllegalStateException()
        coEvery { thumbnailRepository.insert(any()) } returns "new"
        coEvery { thumbnailRepository.delete(any()) } returns Unit

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        viewModel.onImageSelected(Uri.parse("https://example.com"))
        viewModel.onAddClicked()

        try {
            coVerify(exactly = 1) { thumbnailRepository.delete("new") }
            coVerify(exactly = 0) { thumbnailRepository.delete("old") }
            assertThat((viewModel.state.value as AddItemUiState.Loaded).isHomeOpen).isFalse()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `a successful save deletes the old photo after the update`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns ""
        every { savedStateHandle.get<String>("id") } returns "1"
        coEvery { itemRepository.find("1") } returns testItem(id = "1").copy(imagePath = "old")
        coEvery { itemRepository.update(any()) } returns Unit
        coEvery { thumbnailRepository.insert(any()) } returns "new"
        coEvery { thumbnailRepository.delete(any()) } returns Unit

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        viewModel.onImageSelected(Uri.parse("https://example.com"))
        viewModel.onAddClicked()

        try {
            coVerifyOrder {
                thumbnailRepository.insert(any())
                itemRepository.update(match { it.imagePath == "new" })
                thumbnailRepository.delete("old")
            }
            coVerify(exactly = 0) { thumbnailRepository.delete("new") }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `a tag left in the field is saved, trimmed`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<String>("type") } returns "TOPS"
        every { savedStateHandle.get<String>("id") } returns ""
        coEvery { itemRepository.insert(any()) } returns Unit

        val viewModel = AddItemViewModel(savedStateHandle, itemRepository, thumbnailRepository)
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        viewModel.onTextChanged(ItemAttribute.TITLE, "title")
        viewModel.onTextChanged(ItemAttribute.TAG, " summer ")
        viewModel.onTextSubmitted(ItemAttribute.TAG)
        viewModel.onTextChanged(ItemAttribute.TAG, "summer")
        viewModel.onTextSubmitted(ItemAttribute.TAG)
        viewModel.onTextChanged(ItemAttribute.TAG, "linen ")
        viewModel.onAddClicked()

        try {
            val slot = slot<Item>()
            coVerify(exactly = 1) { itemRepository.insert(capture(slot)) }
            assertThat(slot.captured.tags).containsExactly("summer", "linen").inOrder()
        } finally {
            Dispatchers.resetMain()
        }
    }
}
