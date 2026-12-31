package jp.cordea.closet.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Date

@Entity
data class Item(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "type") val type: ItemType,
    @ColumnInfo(name = "created_at") val createdAt: Date,
    @ColumnInfo(name = "updated_at") val updatedAt: Date,
    @ColumnInfo(name = "image_path") val imagePath: String,
    @ColumnInfo(name = "material") val material: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "description") val description: String,
    @ColumnInfo(name = "size") val size: String,
    @ColumnInfo(name = "bust") val bust: Float,
    @ColumnInfo(name = "length") val length: Float,
    @ColumnInfo(name = "height") val height: Float,
    @ColumnInfo(name = "width") val width: Float,
    @ColumnInfo(name = "depth") val depth: Float,
    @ColumnInfo(name = "waist") val waist: Float,
    @ColumnInfo(name = "hip") val hip: Float,
    @ColumnInfo(name = "sleeve_length") val sleeveLength: Float,
    @ColumnInfo(name = "shoulder_width") val shoulderWidth: Float,
    @ColumnInfo(name = "neck_size") val neckSize: Float,
    @ColumnInfo(name = "inseam") val inseam: Float,
    @ColumnInfo(name = "rise") val rise: Float,
    @ColumnInfo(name = "leg_opening") val legOpening: Float,
    @ColumnInfo(name = "knee") val knee: Float,
    @ColumnInfo(name = "thigh") val thigh: Float,
    @ColumnInfo(name = "head_circumference") val headCircumference: Float,
    @ColumnInfo(name = "tags") val tags: List<String>,
    // Added in DB version 2. Items saved before that were entered in centimeters.
    @ColumnInfo(name = "unit", defaultValue = "CM") val unit: MeasurementUnit = MeasurementUnit.CM
) {
    /** Values for display. Measurements are formatted for the device locale, e.g. "1.234,5". */
    fun asMap(): Map<ItemAttribute, String> {
        // A new instance per call: NumberFormat isn't thread-safe and the locale can change.
        val formatter = NumberFormat.getInstance()
        return toMap { formatter.format(it) }
    }

    /**
     * Values for the edit form. Measurements are plain numbers, e.g. "1234.5",
     * so that they parse back with [String.toFloatOrNull] whatever the locale.
     * 0 means "not measured" and is left empty, as it is saved back as 0.
     */
    fun asEditableMap(): Map<ItemAttribute, String> =
        toMap { if (it == 0f) "" else it.toPlainString() }

    // Inline so that it is not a separate call (tests mock Item and call the original asMap).
    private inline fun toMap(formatMeasurement: (Float) -> String): Map<ItemAttribute, String> =
        mapOf(
            ItemAttribute.TITLE to title,
            ItemAttribute.DESCRIPTION to description,
            ItemAttribute.MATERIAL to material,
            ItemAttribute.SIZE to size,
            ItemAttribute.BUST to formatMeasurement(bust),
            ItemAttribute.LENGTH to formatMeasurement(length),
            ItemAttribute.HEIGHT to formatMeasurement(height),
            ItemAttribute.WIDTH to formatMeasurement(width),
            ItemAttribute.DEPTH to formatMeasurement(depth),
            ItemAttribute.WAIST to formatMeasurement(waist),
            ItemAttribute.HIP to formatMeasurement(hip),
            ItemAttribute.SLEEVE_LENGTH to formatMeasurement(sleeveLength),
            ItemAttribute.SHOULDER_WIDTH to formatMeasurement(shoulderWidth),
            ItemAttribute.NECK_SIZE to formatMeasurement(neckSize),
            ItemAttribute.INSEAM to formatMeasurement(inseam),
            ItemAttribute.RISE to formatMeasurement(rise),
            ItemAttribute.LEG_OPENING to formatMeasurement(legOpening),
            ItemAttribute.KNEE to formatMeasurement(knee),
            ItemAttribute.THIGH to formatMeasurement(thigh),
            ItemAttribute.HEAD_CIRCUMFERENCE to formatMeasurement(headCircumference),
        )
}

/** e.g. 2f -> "2", 1.1f -> "1.1", never an exponent or a grouping separator. */
private fun Float.toPlainString(): String =
    if (isFinite()) BigDecimal(toString()).stripTrailingZeros().toPlainString() else toString()
