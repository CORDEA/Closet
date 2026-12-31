package jp.cordea.closet

import com.google.common.truth.Truth.assertThat
import jp.cordea.closet.data.Converters
import jp.cordea.closet.data.ItemType
import jp.cordea.closet.data.MeasurementUnit
import org.junit.Test

class ConvertersTest {
    private val converters = Converters()

    @Test
    fun `known names are read back`() {
        assertThat(converters.fromTypeString("BAGS")).isEqualTo(ItemType.BAGS)
        assertThat(converters.fromUnitString("INCH")).isEqualTo(MeasurementUnit.INCH)
    }

    @Test
    fun `unknown names fall back instead of throwing`() {
        assertThat(converters.fromTypeString("SOCKS")).isEqualTo(ItemType.OTHERS)
        assertThat(converters.fromUnitString("MM")).isEqualTo(MeasurementUnit.CM)
    }
}
