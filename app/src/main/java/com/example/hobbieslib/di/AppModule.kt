package com.example.hobbieslib.di

import android.content.Context
import androidx.room.Room
import com.example.hobbieslib.data.MediaRepository
import com.example.hobbieslib.data.db.AppDatabase
import com.example.hobbieslib.data.db.MediaDao
import com.example.hobbieslib.data.internet.ApiKeyInterceptor
import com.example.hobbieslib.data.internet.ImageApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Database
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "media_db"
        )
            .fallbackToDestructiveMigration()
            .build()

    // DAO
    @Provides
    fun provideDao(db: AppDatabase): MediaDao =
        db.dao()

    // Repository
    @Provides
    @Singleton
    fun provideRepository(dao: MediaDao, api: ImageApi): MediaRepository =
        MediaRepository(dao, api)

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        val client = OkHttpClient.Builder()
            .addInterceptor(ApiKeyInterceptor())
            .build()

        return Retrofit.Builder()
            .baseUrl("https://api.pexels.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    fun provideApi(retrofit: Retrofit): ImageApi =
        retrofit.create(ImageApi::class.java)
}