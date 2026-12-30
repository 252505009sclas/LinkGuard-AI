package com.example.linkguard.di

import android.content.Context
import androidx.room.Room
import com.example.linkguard.BuildConfig
import com.example.linkguard.data.local.BlockedDomainDao
import com.example.linkguard.data.local.LinkGuardDatabase
import com.example.linkguard.data.local.ProtectedAppDao
import com.example.linkguard.data.local.ScanDao
import com.example.linkguard.data.local.UserDao
import com.example.linkguard.data.remote.ThreatIntelApiService
import com.example.linkguard.data.repository.AuthRepositoryImpl
import com.example.linkguard.data.repository.BlockedDomainRepositoryImpl
import com.example.linkguard.data.repository.PreferencesRepositoryImpl
import com.example.linkguard.data.repository.ProtectedAppRepositoryImpl
import com.example.linkguard.data.repository.ScanRepositoryImpl
import com.example.linkguard.data.repository.ThreatIntelRepositoryImpl
import com.example.linkguard.domain.repository.AuthRepository
import com.example.linkguard.domain.repository.BlockedDomainRepository
import com.example.linkguard.domain.repository.PreferencesRepository
import com.example.linkguard.domain.repository.ProtectedAppRepository
import com.example.linkguard.domain.repository.ScanRepository
import com.example.linkguard.domain.repository.ThreatIntelRepository
import com.google.gson.Gson
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LinkGuardDatabase {
        return Room.databaseBuilder(
            context,
            LinkGuardDatabase::class.java,
            "linkguard_ai.db"
        ).fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides
    fun provideScanDao(db: LinkGuardDatabase): ScanDao = db.scanDao()

    @Provides
    fun provideProtectedAppDao(db: LinkGuardDatabase): ProtectedAppDao = db.protectedAppDao()

    @Provides
    fun provideBlockedDomainDao(db: LinkGuardDatabase): BlockedDomainDao = db.blockedDomainDao()

    @Provides
    fun provideUserDao(db: LinkGuardDatabase): UserDao = db.userDao()
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(3, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.THREAT_INTEL_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideThreatIntelApiService(retrofit: Retrofit): ThreatIntelApiService {
        return retrofit.create(ThreatIntelApiService::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindScanRepository(impl: ScanRepositoryImpl): ScanRepository

    @Binds
    @Singleton
    abstract fun bindProtectedAppRepository(impl: ProtectedAppRepositoryImpl): ProtectedAppRepository

    @Binds
    @Singleton
    abstract fun bindBlockedDomainRepository(impl: BlockedDomainRepositoryImpl): BlockedDomainRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindThreatIntelRepository(impl: ThreatIntelRepositoryImpl): ThreatIntelRepository
}
