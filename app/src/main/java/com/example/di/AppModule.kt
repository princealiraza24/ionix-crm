package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.database.AppDatabase
import com.example.data.dao.CrmDao
import com.example.data.repository.CrmRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        // Delegate to the same singleton used by non-Hilt callers (workers, BackupHelper)
        // so there is only ever one AppDatabase instance in the process.
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideCrmDao(database: AppDatabase): CrmDao {
        return database.crmDao()
    }

    @Provides
    @Singleton
    fun provideCrmRepository(crmDao: CrmDao): CrmRepository {
        return CrmRepository(crmDao)
    }
}
