package com.example.skywise.core.database

import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), SkywiseDatabase::class.java, "skywise.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<SkywiseDatabase>().cityDao() }
    single { get<SkywiseDatabase>().weatherCacheDao() }
    single { get<SkywiseDatabase>().tripDao() }
}
