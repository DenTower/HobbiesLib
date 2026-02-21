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

// Аннотация Hilt: этот объект сообщает системе внедрения зависимостей,
// что здесь описано, как создавать нужные объекты приложения.
@Module

// Указываем, что все зависимости из этого модуля будут жить столько же,
// сколько и всё приложение (глобальные синглтоны).
@InstallIn(SingletonComponent::class)
object AppModule {

    // -------- DATABASE --------

    // @Provides говорит Hilt:
    // "Вот функция, которая умеет создавать объект — используй её".
    @Provides

    // @Singleton означает:
    // создаётся только ОДИН экземпляр базы данных на всё приложение.
    @Singleton
    fun provideDatabase(
        // Специальная аннотация Hilt — передай сюда контекст приложения автоматически.
        @ApplicationContext context: Context
    ): AppDatabase =
        // Room — это библиотека Android для работы с SQLite как с объектами.
        Room.databaseBuilder(
            context,                 // контекст приложения
            AppDatabase::class.java, // класс базы данных
            "media_db"               // имя файла базы данных
        )
            // Если структура БД изменилась, а миграции не написаны —
            // база просто удалится и создастся заново.
            // Удобно при разработке, но опасно в продакшене.
            .fallbackToDestructiveMigration()
            .build()


    // -------- DAO --------

    // DAO — это объект доступа к базе данных (Data Access Object).
    // Он содержит функции типа insert(), delete(), getAll() и т.д.
    @Provides
    fun provideDao(db: AppDatabase): MediaDao =
        // Берём DAO из базы
        db.dao()


    // -------- REPOSITORY --------

    // Репозиторий — слой между ViewModel и источниками данных.
    // Он решает:
    // брать данные из БД или из сети.
    @Provides
    @Singleton
    fun provideRepository(
        dao: MediaDao,
        api: ImageApi
    ): MediaRepository =
        // Передаём в репозиторий DAO и API
        MediaRepository(dao, api)


    // -------- RETROFIT (сеть) --------

    // Retrofit — библиотека для HTTP-запросов к серверу.
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {

        // OkHttpClient — низкоуровневый HTTP-клиент
        val client = OkHttpClient.Builder()

            // Interceptor — перехватчик запросов.
            // ApiKeyInterceptor автоматически добавляет API-ключ
            // в каждый сетевой запрос.
            .addInterceptor(ApiKeyInterceptor())

            .build()

        // Создаём Retrofit объект
        return Retrofit.Builder()

            // Базовый URL сервера
            .baseUrl("https://api.pexels.com/")

            // HTTP-клиент
            .client(client)

            // Конвертер JSON → Kotlin объекты
            .addConverterFactory(GsonConverterFactory.create())

            .build()
    }


    // -------- API INTERFACE --------

    // Создаём реализацию интерфейса API.
    // Retrofit сам сгенерирует код, который будет делать HTTP запросы.
    @Provides
    fun provideApi(retrofit: Retrofit): ImageApi =
        retrofit.create(ImageApi::class.java)
}