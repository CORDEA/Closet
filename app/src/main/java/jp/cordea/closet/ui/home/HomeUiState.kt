package jp.cordea.closet.ui.home

import jp.cordea.closet.data.ItemType

data class HomeUiState(
    val state: LoadingState,
    val items: List<HomeItem> = emptyList(),
    val searchResult: List<HomeItem> = emptyList(),
    val isSearchExpanded: Boolean = false,
    val searchQuery: String = "",
    val tags: Map<String, Boolean> = emptyMap(),
    val types: Map<ItemType, Boolean> = emptyMap(),
    val showTypes: Boolean = false,
    val showTags: Boolean = false,
    val selectedType: ItemType? = null
) {
    val tagsEnabled get() = tags.isNotEmpty()
    val typesEnabled get() = types.isNotEmpty()

    /** Number of items per type, only for types that have at least one item. */
    val typeCounts: Map<ItemType, Int>
        get() = items.groupingBy { it.type }.eachCount()
            .toSortedMap(compareBy { it.ordinal })

    /** The selected type filter, or null ("All") if no item of the type remains. */
    val activeType: ItemType?
        get() = selectedType?.takeIf { typeCounts.containsKey(it) }

    val visibleItems: List<HomeItem>
        get() = activeType?.let { type -> items.filter { it.type == type } } ?: items
}

data class HomeItem(
    val id: String,
    val title: String,
    val imagePath: String,
    val tags: List<String>,
    val type: ItemType
)

enum class LoadingState {
    LOADING,
    LOADED,
    FAILED
}
