package jp.cordea.closet.ui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import jp.cordea.closet.R
import jp.cordea.closet.data.ItemType

@Composable
fun ItemType.toLocalizedString(): String {
    return when (this) {
        ItemType.TOPS -> stringResource(R.string.type_tops)
        ItemType.OUTERWEAR -> stringResource(R.string.type_outerwear)
        ItemType.PANTS -> stringResource(R.string.type_pants)
        ItemType.SKIRTS -> stringResource(R.string.type_skirts)
        ItemType.DRESSES -> stringResource(R.string.type_dresses)
        ItemType.SHOES -> stringResource(R.string.type_shoes)
        ItemType.BAGS -> stringResource(R.string.type_bags)
        ItemType.HATS -> stringResource(R.string.type_hats)
        ItemType.RINGS -> stringResource(R.string.type_rings)
        ItemType.OTHERS -> stringResource(R.string.type_others)
    }
}

@Composable
fun ItemType.toNewItemTitle(): String {
    return when (this) {
        ItemType.TOPS -> stringResource(R.string.add_item_new_tops)
        ItemType.OUTERWEAR -> stringResource(R.string.add_item_new_outerwear)
        ItemType.PANTS -> stringResource(R.string.add_item_new_pants)
        ItemType.SKIRTS -> stringResource(R.string.add_item_new_skirts)
        ItemType.DRESSES -> stringResource(R.string.add_item_new_dresses)
        ItemType.SHOES -> stringResource(R.string.add_item_new_shoes)
        ItemType.BAGS -> stringResource(R.string.add_item_new_bags)
        ItemType.HATS -> stringResource(R.string.add_item_new_hats)
        ItemType.RINGS -> stringResource(R.string.add_item_new_rings)
        ItemType.OTHERS -> stringResource(R.string.add_item_new_others)
    }
}

@DrawableRes
fun ItemType.toIconResource(): Int {
    return when (this) {
        ItemType.TOPS -> R.drawable.ic_type_tops
        ItemType.OUTERWEAR -> R.drawable.ic_type_outerwear
        ItemType.PANTS -> R.drawable.ic_type_pants
        ItemType.SKIRTS -> R.drawable.ic_type_skirts
        ItemType.DRESSES -> R.drawable.ic_type_dresses
        ItemType.SHOES -> R.drawable.ic_type_shoes
        ItemType.BAGS -> R.drawable.ic_type_bags
        ItemType.HATS -> R.drawable.ic_type_hats
        ItemType.RINGS -> R.drawable.ic_type_rings
        ItemType.OTHERS -> R.drawable.ic_type_others
    }
}

/**
 * A short summary of the measurements asked for this type,
 * e.g. "Bust, Length, Sleeve Length + 2 more".
 */
@Composable
fun ItemType.toMeasurementSummary(): String {
    val names = attributes.map { it.toLocalizedString() }
    return when {
        this == ItemType.OTHERS -> stringResource(R.string.type_select_any, names.size)
        names.isEmpty() -> stringResource(R.string.type_select_size_only)
        names.size <= SUMMARY_LIMIT -> names.joinToString()
        else -> stringResource(
            R.string.type_select_more,
            names.take(SUMMARY_LIMIT).joinToString(),
            names.size - SUMMARY_LIMIT
        )
    }
}

private const val SUMMARY_LIMIT = 3
