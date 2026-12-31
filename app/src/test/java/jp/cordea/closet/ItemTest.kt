package jp.cordea.closet

import com.google.common.truth.Truth.assertThat
import jp.cordea.closet.data.ItemAttribute
import org.junit.Test

class ItemTest {
    @Test
    fun `asEditableMap gives plain numbers that parse back`() {
        val values = testItem(bust = 1234.5f, length = 2f).asEditableMap()

        assertThat(values[ItemAttribute.BUST]).isEqualTo("1234.5")
        assertThat(values[ItemAttribute.LENGTH]).isEqualTo("2")
        assertThat(values[ItemAttribute.HIP]).isEqualTo("0")
        assertThat(values[ItemAttribute.BUST]?.toFloatOrNull()).isEqualTo(1234.5f)
    }
}
