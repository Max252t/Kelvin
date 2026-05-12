package com.topit.kelvin.core.database

import android.content.Context
import androidx.room.Room
import com.topit.kelvin.core.database.dao.SavedLocationDao
import com.topit.kelvin.core.database.dao.WeatherDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KelvinDatabase =
        Room.databaseBuilder(context, KelvinDatabase::class.java, "kelvin.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideWeatherDao(db: KelvinDatabase): WeatherDao = db.weatherDao()

    @Provides
    fun provideSavedLocationDao(db: KelvinDatabase): SavedLocationDao = db.savedLocationDao()
}
