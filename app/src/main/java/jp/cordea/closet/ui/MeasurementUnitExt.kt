package jp.cordea.closet.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import jp.cordea.closet.R
import jp.cordea.closet.data.MeasurementUnit

/** e.g. "cm" */
@Composable
fun MeasurementUnit.toShortName(): String {
    return when (this) {
        MeasurementUnit.CM -> stringResource(R.string.unit_cm)
        MeasurementUnit.INCH -> stringResource(R.string.unit_inch)
    }
}

/** e.g. "centimeters" */
@Composable
fun MeasurementUnit.toLongName(): String {
    return when (this) {
        MeasurementUnit.CM -> stringResource(R.string.unit_cm_long)
        MeasurementUnit.INCH -> stringResource(R.string.unit_inch_long)
    }
}
