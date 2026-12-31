package jp.cordea.closet

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import jp.cordea.closet.data.MeasurementUnit
import jp.cordea.closet.data.local.AppDatabase
import jp.cordea.closet.data.local.MIGRATION_1_2
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "migration-test.db"

    @Before
    fun setUp() {
        context.deleteDatabase(name)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(name)
    }

    @Test
    fun `migrate from 1 to 2 keeps items and sets cm`() = runTest {
        // A version 1 database, as created by the previous app version.
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL(V1_CREATE_TABLE)
            db.execSQL(
                "INSERT INTO `Item` VALUES ('1', 'TOPS', 1000, 2000, '', 'linen', 'shirt', '', " +
                    "'M', 54, 72, 0, 0, 0, 0, 0, 60.5, 0, 0, 0, 0, 0, 0, 0, 0, '[\"summer\"]')"
            )
            db.version = 1
        }

        val database = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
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

    private companion object {
        const val V1_CREATE_TABLE = "CREATE TABLE IF NOT EXISTS `Item` (`id` TEXT NOT NULL, " +
            "`type` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, " +
            "`image_path` TEXT NOT NULL, `material` TEXT NOT NULL, `title` TEXT NOT NULL, " +
            "`description` TEXT NOT NULL, `size` TEXT NOT NULL, `bust` REAL NOT NULL, " +
            "`length` REAL NOT NULL, `height` REAL NOT NULL, `width` REAL NOT NULL, " +
            "`depth` REAL NOT NULL, `waist` REAL NOT NULL, `hip` REAL NOT NULL, " +
            "`sleeve_length` REAL NOT NULL, `shoulder_width` REAL NOT NULL, " +
            "`neck_size` REAL NOT NULL, `inseam` REAL NOT NULL, `rise` REAL NOT NULL, " +
            "`leg_opening` REAL NOT NULL, `knee` REAL NOT NULL, `thigh` REAL NOT NULL, " +
            "`head_circumference` REAL NOT NULL, `tags` TEXT NOT NULL, PRIMARY KEY(`id`))"
    }
}
