package jp.cordea.closet.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import jp.cordea.closet.R
import jp.cordea.closet.data.ItemType
import jp.cordea.closet.ui.toIconResource
import jp.cordea.closet.ui.toLocalizedString

@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
fun Home(navController: NavController, viewModel: HomeViewModel) {
    LaunchedEffect(navController) {
        val handle = navController.currentBackStackEntry?.savedStateHandle
        val isAdded = handle?.remove<Boolean>("isAdded") ?: false
        if (isAdded) {
            viewModel.onAdded()
        }
        val isDeleted = handle?.remove<Boolean>("isDeleted") ?: false
        if (isDeleted) {
            viewModel.onDeleted()
        }
    }
    val state by viewModel.state.collectAsState()
    val searchBarState = rememberSearchBarState()
    val textFieldState = rememberTextFieldState(initialText = state.searchQuery)
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .collect(viewModel::onSearchQueryChanged)
    }
    val searchInputField = searchInputField(searchBarState, textFieldState)
    val top = @Composable {
        Header(
            itemCount = state.items.size,
            showCount = state.state == LoadingState.LOADED,
            onSettingsClick = { navController.navigate("settings") }
        )
        SearchBar(
            state = searchBarState,
            inputField = searchInputField,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
            colors = searchBarColors()
        )
    }
    ExpandedSearch(
        navController,
        viewModel,
        state,
        searchBarState,
        textFieldState,
        searchInputField
    )
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    navController.navigate("type-select")
                },
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.home_add_item),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        },
    ) { padding ->
        val layoutDirection = LocalLayoutDirection.current
        // With no top bar, the Scaffold's top padding is the status bar inset.
        val containerModifier = Modifier
            .fillMaxSize()
            .padding(
                start = padding.calculateStartPadding(layoutDirection),
                end = padding.calculateEndPadding(layoutDirection),
            )
        if (state.state == LoadingState.LOADED && state.items.isNotEmpty()) {
            // The header and the search bar are part of the grid, so they scroll with the items,
            // and the grid draws edge to edge: its items scroll on under the status bar.
            LazyVerticalGrid(
                modifier = containerModifier,
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding(),
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 96.dp + padding.calculateBottomPadding()
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }, contentType = "top") {
                    Column {
                        top()
                        Spacer(modifier = Modifier.height(16.dp))
                        TypeFilter(
                            counts = state.typeCounts,
                            selected = state.activeType,
                            onSelect = viewModel::onTypeFilterSelected,
                            edgePadding = 20.dp
                        )
                    }
                }
                items(state.visibleItems, key = { it.id }) {
                    Item(it) {
                        navController.navigate("item-details/${it.id}")
                    }
                }
            }
        } else {
            Column(modifier = containerModifier.padding(top = padding.calculateTopPadding())) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    top()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (state.state) {
                        LoadingState.FAILED -> Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(stringResource(R.string.load_failure_body))
                            Spacer(Modifier.height(32.dp))
                            Button(onClick = viewModel::onReload) {
                                Text(stringResource(R.string.load_failure_button))
                            }
                        }

                        LoadingState.LOADED -> Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = stringResource(R.string.home_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LoadingState.LOADING -> CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(itemCount: Int, showCount: Boolean, onSettingsClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge
            )
            if (showCount) {
                Text(
                    text = pluralStringResource(R.plurals.home_item_count, itemCount, itemCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        OutlinedIconButton(
            modifier = Modifier.size(44.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = IconButtonDefaults.outlinedIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            onClick = onSettingsClick
        ) {
            Icon(
                modifier = Modifier.size(20.dp),
                imageVector = Icons.Default.Tune,
                contentDescription = stringResource(R.string.action_settings)
            )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun searchBarColors() = SearchBarDefaults.colors(
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
)

/**
 * The search input field, shared by the collapsed search bar and the full-screen search.
 * The query lives in [textFieldState] and is passed on to the ViewModel, which searches with it;
 * whether the search is expanded lives in [SearchBarState] and survives configuration changes.
 * Both are kept by [Home], since the collapsed bar scrolls with the grid and can leave composition.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun searchInputField(
    searchBarState: SearchBarState,
    textFieldState: TextFieldState
): @Composable () -> Unit {
    val scope = rememberCoroutineScope()
    return {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            // Results update as the query is typed.
            onSearch = {},
            placeholder = {
                Text(stringResource(R.string.home_search_placeholder))
            },
            leadingIcon = {
                if (searchBarState.currentValue == SearchBarValue.Expanded) {
                    IconButton(onClick = {
                        textFieldState.clearText()
                        scope.launch { searchBarState.animateToCollapsed() }
                    }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.action_close)
                        )
                    }
                } else {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null
                    )
                }
            }
        )
    }
}

/**
 * The full-screen search, shown when the search bar is expanded. Opening a result collapses it
 * and clears [textFieldState], so back from the details returns to Home.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
private fun ExpandedSearch(
    navController: NavController,
    viewModel: HomeViewModel,
    state: HomeUiState,
    searchBarState: SearchBarState,
    textFieldState: TextFieldState,
    inputField: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = inputField,
        colors = searchBarColors()
    ) {
        if (state.showTags) {
            TagsController(
                state.tags,
                onDismiss = {
                    viewModel.onTagsDismissed()
                },
                onCheckedChange = { key, selected ->
                    viewModel.onTagCheckedChanged(key, selected)
                }
            )
        }
        if (state.showTypes) {
            TypesController(
                state.types,
                onDismiss = {
                    viewModel.onTypesDismissed()
                },
                onCheckedChange = { key, selected ->
                    viewModel.onTypeCheckedChanged(key, selected)
                }
            )
        }
        LazyColumn {
            if (state.typesEnabled || state.tagsEnabled) {
                item {
                    FlowRow(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                    ) {
                        if (state.typesEnabled) {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    viewModel.onTypesClicked()
                                },
                                label = {
                                    Text(stringResource(R.string.home_search_types))
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        if (state.tagsEnabled) {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    viewModel.onTagsClicked()
                                },
                                label = {
                                    Text(stringResource(R.string.home_search_tags))
                                }
                            )
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
            items(state.searchResult) {
                SearchResult(it) {
                    // Opening a result ends the search, as closing it does: back from the details
                    // then returns to Home, not to the search. The search is collapsed at once,
                    // before navigating, since it is drawn in a window of its own, above every
                    // destination, and would otherwise cover the details screen.
                    scope.launch {
                        textFieldState.clearText()
                        searchBarState.snapTo(0f)
                        navController.navigate("item-details/${it.id}")
                    }
                }
            }
        }
    }
}

@Composable
private fun TypeFilter(
    counts: Map<ItemType, Int>,
    selected: ItemType?,
    onSelect: (ItemType?) -> Unit,
    edgePadding: Dp
) {
    LazyRow(
        modifier = Modifier.layout { measurable, constraints ->
            // Widen the row past the parent's horizontal padding, so the chips scroll out at the
            // screen edges; contentPadding keeps the first and last chip aligned with the grid.
            val extra = (edgePadding * 2).roundToPx()
            val placeable = measurable.measure(
                constraints.copy(
                    minWidth = constraints.minWidth + extra,
                    maxWidth = constraints.maxWidth + extra
                )
            )
            layout(constraints.maxWidth, placeable.height) {
                placeable.place(-extra / 2, 0)
            }
        },
        contentPadding = PaddingValues(horizontal = edgePadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            TypeChip(
                label = stringResource(R.string.home_filter_all),
                count = null,
                selected = selected == null,
                onClick = { onSelect(null) }
            )
        }
        items(counts.toList()) { (type, count) ->
            TypeChip(
                label = type.toLocalizedString(),
                count = count,
                selected = selected == type,
                onClick = { onSelect(type) }
            )
        }
    }
}

@Composable
private fun TypeChip(label: String, count: Int?, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        modifier = Modifier.height(36.dp),
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = MaterialTheme.colorScheme.onSurface,
            selectedLabelColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.onSurface,
        ),
        label = {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            if (count != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) {
                        LocalContentColor.current
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    )
}

@Composable
private fun SearchResult(item: HomeItem, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable {
                onClick()
            }
    ) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun Item(item: HomeItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio = 3f / 4f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (item.imagePath.isBlank()) {
                Icon(
                    modifier = Modifier.size(40.dp),
                    painter = painterResource(item.type.toIconResource()),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDescription = null
                )
            } else {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = item.imagePath,
                    contentScale = ContentScale.Crop,
                    contentDescription = null
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        // The card is clipped to rounded corners for the ripple; the padding keeps the text
        // clear of the bottom corners, which would otherwise cut into it.
        Column(modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildList {
                    add(item.type.toLocalizedString())
                    if (item.tags.isNotEmpty()) add(item.tags.joinToString())
                }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun TypesController(
    values: Map<ItemType, Boolean>,
    onDismiss: () -> Unit,
    onCheckedChange: (ItemType, Boolean) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier.padding(16.dp)
        ) {
            items(values.toList()) { (tag, selected) ->
                SelectableItem(
                    title = tag.toLocalizedString(),
                    selected = selected,
                ) {
                    onCheckedChange(tag, it)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun TagsController(
    values: Map<String, Boolean>,
    onDismiss: () -> Unit,
    onCheckedChange: (String, Boolean) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier.padding(16.dp)
        ) {
            items(values.toList()) { (tag, selected) ->
                SelectableItem(
                    title = tag,
                    selected = selected,
                ) {
                    onCheckedChange(tag, it)
                }
            }
        }
    }
}

@Composable
private fun SelectableItem(
    title: String,
    selected: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = selected,
                onCheckedChange = onCheckedChange,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = title)
        }
    }
}

@Preview
@Composable
private fun Preview() {
//    Home(rememberNavController())
}
