package com.example.skywise.di

import org.koin.core.module.Module

val appModules: List<Module> = listOf(
    networkModule,
    databaseModule,
    repositoryModule
)
