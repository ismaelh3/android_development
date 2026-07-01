package com.example.shoppinglist.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import com.example.shoppinglist.data.AppDatabase
import com.example.shoppinglist.data.ShoppingDAO

@InstallIn(SingletonComponent::class)
@Module
class DatabaseModule {

    @Provides
    fun provideShoppingDAO(appDatabase: AppDatabase) : ShoppingDAO {
        return appDatabase.shoppingDao()
    }

    @Provides
    fun provideShoppingDatabase(
        @ApplicationContext appContext: Context) : AppDatabase {
        return AppDatabase.getDatabase(appContext)
    }

}