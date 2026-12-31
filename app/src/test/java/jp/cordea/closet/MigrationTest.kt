package jp.cordea.closet

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import jp.cordea.closet.data.MeasurementUnit
import jp.cordea.closet.data.local.AppDatabase
import jp.cordea.closet.data.local.MIGRATION_1_2
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val name = "migration-test.db"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun `migrate from 1 to 2`() {
        // Built from app/schemas/.../1.json.
        helper.createDatabase(name, 1).use { db ->
            db.execSQL(
                "INSERT INTO `Item` VALUES ('1', 'TOPS', 1000, 2000, '', 'linen', 'shirt', '', " +
                    "'M', 54, 72, 0, 0, 0, 0, 0, 60.5, 0, 0, 0, 0, 0, 0, 0, 0, '[\"summer\"]')"
            )
        }

        // Validates the migrated schema against 2.json.
        helper.runMigrationsAndValidate(name, 2, true, MIGRATION_1_2).use { db ->
            db.query("SELECT `unit` FROM `Item` WHERE `id` = '1'").use { cursor ->
                assertThat(cursor.moveToFirst()).isTrue()
                assertThat(cursor.getString(0)).isEqualTo("CM")
            }
        }
    }

    @Test
    fun `migrated items can be read by room`() = runTest {
        helper.createDatabase(name, 1).use { db ->
            db.execSQL(
                "INSERT INTO `Item` VALUES ('1', 'TOPS', 1000, 2000, '', 'linen', 'shirt', '', " +
                    "'M', 54, 72, 0, 0, 0, 0, 0, 60.5, 0, 0, 0, 0, 0, 0, 0, 0, '[\"summer\"]')"
            )
        }

        val database = Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java,
            name
        ).addMigrations(MIGRATION_1_2).build()
        try {
            val item = database.itemDao().find("1")
            assertThat(item.title).isEqualTo("shirt")
            assertThat(item.bust).isEqualTo(54f)
            assertThat(item.sleeveLength).isEqualTo(60.5f)
            assertThat(item.tags).containsExactly("summer")
            assertThat(item.unit).isEqualTo(MeasurementUnit.CM)
        } finally {
            database.close()
        }
    }
}
