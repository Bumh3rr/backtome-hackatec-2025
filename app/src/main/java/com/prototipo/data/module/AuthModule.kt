package com.prototipo.data.module

import com.prototipo.data.repository.AuthRepository
import com.prototipo.data.repository.implement.AuthRepositoryImp
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds
    abstract fun bindAuthRepository(auth: AuthRepositoryImp): AuthRepository
}