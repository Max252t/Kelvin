package com.topit.kelvin.data.places.di

import com.topit.kelvin.core.network.GeocodingApi
import com.topit.kelvin.data.places.repository.PlacesRepositoryImpl
import com.topit.kelvin.domain.repository.PlacesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlacesDataModule {

    @Binds
    abstract fun bindPlacesRepository(impl: PlacesRepositoryImpl): PlacesRepository

    companion object {

        @Provides
        @Singleton
        fun provideGeocodingApi(retrofit: Retrofit): GeocodingApi =
            retrofit.create(GeocodingApi::class.java)
    }
}
