package jp.cordea.closet.ui.add_item

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import jp.cordea.closet.data.MeasurementUnit
import jp.cordea.closet.ui.toLongName
import jp.cordea.closet.ui.toShortName
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import jp.cordea.closet.R
import jp.cordea.closet.data.ItemAttribute
import jp.cordea.closet.ui.toKeyboardType
import jp.cordea.closet.ui.toLocalizedString
import jp.cordea.closet.ui.toNewItemTitle

@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
fun AddItem(navController: NavController, viewModel: AddItemViewModel) {
    val behavior = TopAppBarDefaults.pinnedScrollBehavior()
    val value by viewModel.state.collectAsState()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when {
                            !viewModel.isNew -> stringResource(R.string.add_item_edit)
                            value is AddItemUiState.Loaded ->
                                (value as AddItemUiState.Loaded).type.toNewItemTitle()

                            else -> ""
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.action_close),
                        )
                    }
                },
                actions = {
                    TextButton(
                        enabled = value.canAdd,
                        onClick = viewModel::onAddClicked
                    ) {
                        Text(
                            text = stringResource(R.string.add_item_save),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = MaterialTheme.typography.bodyMedium.fontSize
                            )
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                ),
                scrollBehavior = behavior
            )
        },
        bottomBar = {
            if (value.canAdd && !WindowInsets.isImeVisible) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp)
                                .height(52.dp),
                            onClick = viewModel::onAddClicked
                        ) {
                            Text(
                                text = stringResource(R.string.add_item_save_item),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        },
        modifier = Modifier.nestedScroll(behavior.nestedScrollConnection)
    ) { padding ->
        val layoutDirection = LocalLayoutDirection.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = padding.calculateTopPadding(),
                    start = padding.calculateStartPadding(layoutDirection),
                    end = padding.calculateEndPadding(layoutDirection),
                )
        ) {
            when (val e = value) {
                AddItemUiState.Failed -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.load_failure_body))
                    Spacer(Modifier.height(32.dp))
                    Button(onClick = viewModel::onReload) {
                        Text(stringResource(R.string.load_failure_button))
                    }
                }

                is AddItemUiState.Loaded -> Body(
                    navController,
                    viewModel,
                    e,
                    PaddingValues(
                        top = 16.dp,
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 24.dp + padding.calculateBottomPadding()
                    )
                )

                AddItemUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
private fun Body(
    navController: NavController,
    viewModel: AddItemViewModel,
    state: AddItemUiState.Loaded,
    contentPadding: PaddingValues
) {
    LaunchedEffect(state.isHomeOpen) {
        if (state.isHomeOpen) {
            navController.popBackStack(route = "home", inclusive = false)
            navController.currentBackStackEntry?.savedStateHandle?.set("isAdded", true)
            viewModel.onHomeOpened()
        }
    }
    val context = LocalContext.current
    LaunchedEffect(state.hasAddingError) {
        if (state.hasAddingError) {
            Toast
                .makeText(context, R.string.add_failure_error, Toast.LENGTH_SHORT)
                .show()
            viewModel.onAddingErrorShown()
        }
    }
    val onTextChange = { attribute: ItemAttribute, value: String ->
        viewModel.onTextChanged(attribute, value)
    }
    val onTextSubmit = { attribute: ItemAttribute -> viewModel.onTextSubmitted(attribute) }
    LazyColumn(
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Thumbnail(state, viewModel::onImageSelected) }
        item {
            Section(stringResource(R.string.add_item_basics)) {
                Field(
                    state,
                    ItemAttribute.TITLE,
                    label = stringResource(
                        R.string.add_item_required,
                        ItemAttribute.TITLE.toLocalizedString()
                    ),
                    onTextChange = onTextChange,
                    onTextSubmit = onTextSubmit,
                    error = if (state.hasTitleError) stringResource(R.string.attribute_title_error) else "",
                )
                Field(
                    state,
                    ItemAttribute.DESCRIPTION,
                    singleLine = false,
                    onTextChange = onTextChange,
                    onTextSubmit = onTextSubmit,
                )
                Field(
                    state,
                    ItemAttribute.MATERIAL,
                    placeholder = stringResource(R.string.add_item_material_placeholder),
                    onTextChange = onTextChange,
                    onTextSubmit = onTextSubmit,
                )
            }
        }
        item {
            Section(
                title = stringResource(R.string.add_item_size_and_fit),
                header = if (state.type.attributes.isEmpty()) {
                    null
                } else {
                    {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.add_item_size_and_fit),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = stringResource(
                                    R.string.add_item_measurements_in,
                                    state.unit.toLongName()
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        UnitPicker(state.unit, viewModel::onUnitSelected)
                    }
                }
            ) {
                Field(
                    state,
                    ItemAttribute.SIZE,
                    onTextChange = onTextChange,
                    onTextSubmit = onTextSubmit,
                )
                state.type.attributes.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { attr ->
                            Field(
                                state,
                                attr,
                                modifier = Modifier.weight(1f),
                                placeholder = "—",
                                onTextChange = onTextChange,
                                onTextSubmit = onTextSubmit,
                            )
                        }
                        if (row.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item {
            Tags(state, viewModel, onTextChange, onTextSubmit)
        }
    }
}

@Composable
private fun Section(
    title: String,
    header: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (header == null) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    content = header
                )
            }
            content()
        }
    }
}

@Composable
private fun UnitPicker(selected: MeasurementUnit, onSelect: (MeasurementUnit) -> Unit) {
    val description = stringResource(R.string.add_item_unit)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp)
            .selectableGroup()
            .semantics { contentDescription = description }
    ) {
        MeasurementUnit.entries.forEach { unit ->
            val isSelected = unit == selected
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .widthIn(min = 52.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(unit) }
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = unit.toShortName(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun Tags(
    state: AddItemUiState.Loaded,
    viewModel: AddItemViewModel,
    onTextChange: (ItemAttribute, String) -> Unit,
    onTextSubmit: (ItemAttribute) -> Unit
) {
    Section(stringResource(R.string.add_item_tags)) {
        if (state.tags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.tags.forEach {
                    TagChip(it) {
                        viewModel.onTagClicked(it)
                    }
                }
            }
        }
        Field(
            state,
            ItemAttribute.TAG,
            label = null,
            placeholder = stringResource(R.string.add_item_tag_placeholder),
            onTextChange = onTextChange,
            onTextSubmit = onTextSubmit,
        )
    }
}

@Composable
private fun Thumbnail(state: AddItemUiState.Loaded, onImageSelect: (Uri?) -> Unit) {
    val pickMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
        onImageSelect,
    )
    val dashColor = MaterialTheme.colorScheme.tertiary
    val isBlank = state.imagePath.isBlank()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(ratio = 4f / 3f)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .then(
                if (isBlank) {
                    Modifier.drawBehind {
                        val stroke = 1.5.dp.toPx()
                        drawRoundRect(
                            color = dashColor,
                            topLeft = Offset(stroke / 2, stroke / 2),
                            size = Size(
                                size.width - stroke,
                                size.height - stroke
                            ),
                            cornerRadius = CornerRadius(20.dp.toPx()),
                            style = Stroke(
                                width = stroke,
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(6.dp.toPx(), 4.dp.toPx())
                                )
                            )
                        )
                    }
                } else {
                    Modifier
                }
            )
            .clickable {
                pickMedia.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (isBlank) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.AddPhotoAlternate,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.add_item_add_photo),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            AsyncImage(
                modifier = Modifier.fillMaxSize(),
                model = state.imagePath,
                contentScale = ContentScale.Crop,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun Field(
    state: AddItemUiState.Loaded,
    attribute: ItemAttribute,
    onTextSubmit: (ItemAttribute) -> Unit,
    onTextChange: (ItemAttribute, String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = attribute.toLocalizedString(),
    placeholder: String = "",
    singleLine: Boolean = true,
    error: String = ""
) {
    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (singleLine) Modifier else Modifier.height(104.dp))
                .then(
                    if (label == null) {
                        Modifier.semantics { contentDescription = placeholder }
                    } else {
                        Modifier
                    }
                ),
            shape = RoundedCornerShape(12.dp),
            isError = error.isNotBlank(),
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder) }
            } else {
                null
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            value = state.values.getOrDefault(attribute, ""),
            keyboardActions = KeyboardActions(
                onDone = { onTextSubmit(attribute) }
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = attribute.toKeyboardType()
            ),
            onValueChange = { onTextChange(attribute, it) },
            singleLine = singleLine
        )
        if (error.isNotBlank()) {
            Text(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun TagChip(value: String, onClick: () -> Unit) {
    val removeLabel = stringResource(R.string.add_item_remove_tag, value)
    InputChip(
        modifier = Modifier
            .height(36.dp)
            .semantics { contentDescription = removeLabel },
        selected = false,
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        border = null,
        colors = InputChipDefaults.inputChipColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            trailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        label = { Text(value, style = MaterialTheme.typography.labelMedium) },
        trailingIcon = {
            Icon(
                modifier = Modifier.size(14.dp),
                imageVector = Icons.Default.Close,
                contentDescription = null
            )
        }
    )
}

@Preview
@Composable
private fun Preview() {
//    AddItem(ItemType.OUTERWEAR)
}
