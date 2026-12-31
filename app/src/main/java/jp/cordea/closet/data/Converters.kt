package jp.cordea.closet.data

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long): Date = Date(value)

    @TypeConverter
    fun fromDate(value: Date): Long = value.time

    @TypeConverter
    // Unknown names (e.g. from a newer version, restored from a backup) fall back
    // instead of failing every query that reads the item.
    fun fromTypeString(value: String): ItemType =
        ItemType.entries.firstOrNull { it.name == value } ?: ItemType.OTHERS

    @TypeConverter
    fun fromType(value: ItemType): String = value.name

    @TypeConverter
    fun fromUnitString(value: String): MeasurementUnit =
        MeasurementUnit.entries.firstOrNull { it.name == value } ?: MeasurementUnit.CM

    @TypeConverter
    fun fromUnit(value: MeasurementUnit): String = value.name

    @TypeConverter
    fun fromListJson(value: String): List<String> = Json.decodeFromString(value)

    @TypeConverter
    fun fromList(value: List<String>): String = Json.encodeToString(value)
}
