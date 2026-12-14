package com.example.skywise.di

import androidx.room.Room
import com.example.skywise.core.database.SkywiseDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {

    single {
        Room.databaseBuilder(
            androidContext(),
            SkywiseDatabase::class.java,
            "skywise_database"
        ).build()
    }

    single { get<SkywiseDatabase>().cityDao() }

    single { get<SkywiseDatabase>().tripDao() }

    single { get<SkywiseDatabase>().weatherCacheDao() }
}
