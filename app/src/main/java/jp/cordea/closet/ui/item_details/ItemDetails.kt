package jp.cordea.closet.ui.item_details

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.navigation.NavController
import coil.compose.AsyncImage
import jp.cordea.closet.R
import jp.cordea.closet.data.ItemAttribute
import jp.cordea.closet.ui.toIconResource
import jp.cordea.closet.ui.toLocalizedString
import jp.cordea.closet.ui.toShortName
import java.text.DateFormat
import java.util.Date

@Composable
fun ItemDetails(navController: NavController, viewModel: ItemDetailsViewModel) {
    val value by viewModel.state.collectAsState()
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (val e = value) {
                ItemDetailsUiState.Failed -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.load_failure_body))
                    Spacer(Modifier.height(32.dp))
                    Button(onClick = viewModel::onReload) {
                        Text(stringResource(R.string.load_failure_button))
                    }
                }

                is ItemDetailsUiState.Loaded -> Body(navController, viewModel, e)
                ItemDetailsUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RoundButton(
                    onClick = { navController.popBackStack() }
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                    )
                }
                RoundButton(
                    enabled = value.canEdit,
                    onClick = viewModel::onEditClicked
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.action_edit),
                    )
                }
            }
        }
    }
}

@Composable
private fun RoundButton(
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    IconButton(
        modifier = Modifier
            .size(44.dp)
            .shadow(elevation = 4.dp, shape = CircleShape),
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
        ),
        onClick = onClick,
        content = content
    )
}

@Composable
private fun Body(
    navController: NavController,
    viewModel: ItemDetailsViewModel,
    state: ItemDetailsUiState.Loaded
) {
    LaunchedEffect(state.isEditOpen) {
        if (state.isEditOpen) {
            navController.navigate("add-item?id=${state.id}")
            viewModel.onEditOpened()
        }
    }
    LaunchedEffect(state.isHomeOpen) {
        if (state.isHomeOpen) {
            navController.popBackStack(route = "home", inclusive = false)
            navController.currentBackStackEntry?.savedStateHandle?.set("isDeleted", true)
            viewModel.onHomeOpened()
        }
    }
    val context = LocalContext.current
    LaunchedEffect(state.hasDeletingError) {
        if (state.hasDeletingError) {
            Toast
                .makeText(context, R.string.delete_failure_error, Toast.LENGTH_SHORT)
                .show()
            viewModel.onDeletingErrorShown()
        }
    }
    if (state.isDeleteDialogOpen) {
        AlertDialog(
            onDismissRequest = {
                viewModel.onDeleteDialogDismissed()
            },
            title = {
                Text(stringResource(R.string.item_details_delete_title))
            },
            text = {
                Text(stringResource(R.string.item_details_delete_body))
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onDeleteDialogConfirmed()
                }) {
                    Text(stringResource(R.string.item_details_delete_positive_button))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.onDeleteDialogDismissed()
                }) {
                    Text(stringResource(R.string.item_details_delete_negative_button))
                }
            }
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Hero(state)
        Column(
            modifier = Modifier
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Heading(state)
            Tags(state.tags)
            if (state.type.attributes.isNotEmpty()) {
                Measurements(state, onAddClick = viewModel::onEditClicked)
            }
            val material = state.values.getOrDefault(ItemAttribute.MATERIAL, "")
            if (material.isNotBlank()) {
                Material(material)
            }
            Dates(state.createdAt, state.updatedAt)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    onClick = viewModel::onEditClicked
                ) {
                    Text(
                        text = stringResource(R.string.item_details_edit),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    modifier = Modifier.height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    onClick = viewModel::onDeleteClicked
                ) {
                    Text(
                        text = stringResource(R.string.item_details_delete),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun Hero(state: ItemDetailsUiState.Loaded) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (state.showThumbnail) 440.dp else 240.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (state.showThumbnail) {
            AsyncImage(
                model = state.imagePath,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                contentDescription = null
            )
        } else {
            Icon(
                modifier = Modifier.size(48.dp),
                painter = painterResource(state.type.toIconResource()),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun Heading(state: ItemDetailsUiState.Loaded) {
    Column {
        val type = state.type.toLocalizedString()
        val size = state.values.getOrDefault(ItemAttribute.SIZE, "")
        Text(
            text = if (size.isBlank()) {
                type
            } else {
                stringResource(R.string.item_details_overline, type, size)
            }.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.08.em
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = state.title,
            style = MaterialTheme.typography.headlineMedium
        )
        if (state.showDescription) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.values.getOrDefault(ItemAttribute.DESCRIPTION, ""),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun Tags(tags: List<String>) {
    if (tags.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tags.forEach {
            Box(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content
    )
}

@Composable
private fun Measurements(state: ItemDetailsUiState.Loaded, onAddClick: () -> Unit) {
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.item_details_measurements),
                    style = MaterialTheme.typography.titleSmall
                )
                Box(
                    modifier = Modifier
                        .height(24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.unit.toShortName(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
            }
            state.measuredAttributes.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { attribute ->
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.values.getOrDefault(attribute, ""),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = attribute.toLocalizedString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            val unmeasured = state.unmeasuredAttributes
            if (unmeasured.isNotEmpty()) {
                Column {
                    if (state.measuredAttributes.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            modifier = Modifier.weight(1f),
                            text = stringResource(
                                R.string.item_details_not_measured,
                                unmeasured.map { it.toLocalizedString() }.joinToString()
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        TextButton(onClick = onAddClick) {
                            Text(
                                text = stringResource(R.string.item_details_add),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Material(value: String) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = ItemAttribute.MATERIAL.toLocalizedString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun Dates(createdAt: Date, updatedAt: Date) {
    val format = DateFormat.getDateInstance(DateFormat.MEDIUM)
    Text(
        text = stringResource(
            R.string.item_details_dates,
            format.format(createdAt),
            format.format(updatedAt)
        ),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview
@Composable
private fun Preview() {
//    ItemDetails(ItemType.OUTERWEAR)
}
