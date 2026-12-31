package jp.cordea.closet.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds the measurement unit. Existing items keep centimeters. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `Item` ADD COLUMN `unit` TEXT NOT NULL DEFAULT 'CM'")
    }
}
