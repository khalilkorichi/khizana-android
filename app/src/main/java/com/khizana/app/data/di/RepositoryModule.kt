package com.khizana.app.data.di

import com.khizana.app.data.repository.FirebaseAuthRepositoryImpl
import com.khizana.app.data.repository.FirestoreSizingRepoImpl
import com.khizana.app.data.repository.FirestoreWardrobeRepoImpl
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.SizingRepository
import com.khizana.app.domain.repository.WardrobeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: FirebaseAuthRepositoryImpl,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSizingRepository(
        impl: FirestoreSizingRepoImpl,
    ): SizingRepository

    @Binds
    @Singleton
    abstract fun bindWardrobeRepository(
        impl: FirestoreWardrobeRepoImpl,
    ): WardrobeRepository
}
