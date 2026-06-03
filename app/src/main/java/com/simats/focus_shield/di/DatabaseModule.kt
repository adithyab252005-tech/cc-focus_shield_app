package com.simats.focus_shield.di

import android.content.Context
import androidx.room.Room
import com.simats.focus_shield.data.local.AppDatabase
import com.simats.focus_shield.data.local.dao.FocusSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "focus_shield.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideFocusSessionDao(database: AppDatabase): FocusSessionDao {
        return database.focusSessionDao()
    }

    @Provides
    @Singleton
    fun provideBlockedAppRuleDao(database: AppDatabase): com.simats.focus_shield.data.local.dao.BlockedAppRuleDao {
        return database.blockedAppRuleDao()
    }
}
