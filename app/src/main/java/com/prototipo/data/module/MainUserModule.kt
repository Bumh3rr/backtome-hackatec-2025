package com.prototipo.data.module

import com.prototipo.data.repository.MainUserRepository
import com.prototipo.data.repository.NoteRepository
import com.prototipo.data.repository.PsychologistRepository
import com.prototipo.data.repository.implement.MainUserRepositoryImp
import com.prototipo.data.repository.implement.NoteRepositoryImp
import com.prototipo.data.repository.implement.PsychologistRepositoryImp
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class MainUserModule {
    @Binds
    abstract fun bindMainUserRepository(mainUserRepository: MainUserRepositoryImp): MainUserRepository

    @Binds
    abstract fun bindPsychologistRepository(psychologistRepository: PsychologistRepositoryImp): PsychologistRepository

    @Binds
    abstract fun bindNoteRepository(noteRepository: NoteRepositoryImp): NoteRepository
}