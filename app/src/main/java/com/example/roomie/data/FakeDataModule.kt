package com.example.roomie.data

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Gives the screens the in-memory demo data until the app has a backend to talk to. */
@Module
@InstallIn(SingletonComponent::class)
object FakeDataModule {

    @Provides
    @Singleton
    fun provideRoomieRepository(): RoomieRepository = FakeRoomieRepository
}
