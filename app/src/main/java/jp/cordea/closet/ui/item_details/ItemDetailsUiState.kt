package jp.cordea.closet.ui.item_details

import jp.cordea.closet.data.ItemAttribute
import jp.cordea.closet.data.ItemType
import jp.cordea.closet.data.MeasurementUnit
import java.text.NumberFormat
import java.util.Date

sealed class ItemDetailsUiState {
    data object Loading : ItemDetailsUiState()

    data class Loaded(
        val id: String = "",
        val type: ItemType = ItemType.TOPS,
        val createdAt: Date = Date(),
        val updatedAt: Date = Date(),
        val imagePath: String = "",
        val values: Map<ItemAttribute, String> = emptyMap(),
        val tags: List<String> = emptyList(),
        val unit: MeasurementUnit = MeasurementUnit.CM,
        val isEditOpen: Boolean = false,
        val isHomeOpen: Boolean = false,
        val isDeleteDialogOpen: Boolean = false,
        val hasDeletingError: Boolean = false
    ) : ItemDetailsUiState() {

        val showThumbnail: Boolean get() = imagePath.isNotBlank()

        val showDescription: Boolean
            get() = values.getOrDefault(ItemAttribute.DESCRIPTION, "").isNotBlank()

        /** Measurements of this type that have a value. 0 is stored for "not measured". */
        val measuredAttributes: List<ItemAttribute>
            get() = type.attributes.filter { isMeasured(it) }

        val unmeasuredAttributes: List<ItemAttribute>
            get() = type.attributes.filterNot { isMeasured(it) }

        private fun isMeasured(attribute: ItemAttribute): Boolean {
            val value = values[attribute]
            if (value.isNullOrBlank()) return false
            val number = runCatching { NumberFormat.getInstance().parse(value) }.getOrNull()
            return number == null || number.toDouble() != 0.0
        }
    }

    data object Failed : ItemDetailsUiState()

    val title: String
        get() = when (this) {
            Failed -> "-"
            is Loaded -> values.getOrDefault(ItemAttribute.TITLE, "")
            Loading -> "-"
        }

    val canEdit: Boolean
        get() = when (this) {
            Failed -> false
            is Loaded -> true
            Loading -> false
        }
}
