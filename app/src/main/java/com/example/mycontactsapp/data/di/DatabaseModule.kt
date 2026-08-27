package com.example.mycontactsapp.data.di

import android.content.Context
import androidx.room.Room
import com.example.mycontactsapp.data.local.AppDatabase
import com.example.mycontactsapp.data.local.ContactoDao
import com.example.mycontactsapp.data.local.PreferenciasApp
import com.example.mycontactsapp.data.local.UsuarioDao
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "mycontacts.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideContactoDao(db: AppDatabase): ContactoDao = db.contactoDao()

    @Provides
    fun provideUsuarioDao(db: AppDatabase): UsuarioDao = db.usuarioDao()

    @Provides
    @Singleton
    fun providePreferenciasApp(@ApplicationContext context: Context): PreferenciasApp =
        PreferenciasApp(context)
}
