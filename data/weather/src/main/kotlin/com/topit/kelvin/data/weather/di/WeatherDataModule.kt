package com.topit.kelvin.data.weather.di

import com.topit.kelvin.data.weather.remote.OpenMeteoApi
import com.topit.kelvin.data.weather.repository.WeatherRepositoryImpl
import com.topit.kelvin.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WeatherDataModule {

    @Binds
    abstract fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository

    companion object {

        @Provides
        @Singleton
        fun provideOpenMeteoApi(retrofit: Retrofit): OpenMeteoApi =
            retrofit.create(OpenMeteoApi::class.java)
    }
}
