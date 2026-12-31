package jp.cordea.closet

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jp.cordea.closet.data.local.AppDatabase
import jp.cordea.closet.data.local.MIGRATION_1_2
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ) = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "jp.cordea.closet.database"
    ).addMigrations(MIGRATION_1_2).build()

    @Provides
    @Singleton
    fun provideItemDao(database: AppDatabase) = database.itemDao()
}
