package com.example.foodhub

import android.app.Application
import androidx.room.Room
import com.example.foodhub.data.local.CartRepositoryImpl
import com.example.foodhub.data.local.PizzaDao
import com.example.foodhub.data.local.PizzaDatabase
import com.example.foodhub.data.remote.AuthRepositoryImpl
import com.example.foodhub.data.remote.PizzaRepositoryImpl
import com.example.foodhub.data.remote.StripeApiService
import com.example.foodhub.domain.repository.AuthRepository
import com.example.foodhub.domain.repository.CartRepository

import com.example.foodhub.domain.repository.PizzaRepository
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun providePizzaDatabase(app: Application): PizzaDatabase {
        return Room.databaseBuilder(
            app,
            PizzaDatabase::class.java,
            "pizza-db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun providePizzaDao(database: PizzaDatabase): PizzaDao = database.pizzaDao()

    // Domain Repository Interfaces with their implementations
    @Provides
    @Singleton
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository = impl

    @Provides
    @Singleton
    fun providePizzaRepository(
        firestore: FirebaseFirestore,
        pizzaDao: PizzaDao
    ): PizzaRepository = PizzaRepositoryImpl(firestore, pizzaDao)

    @Provides
    @Singleton
    fun provideCartRepository(impl: CartRepositoryImpl): CartRepository = impl

    // Points repository binding for OfferWall
    @Provides
    @Singleton
    fun providePointsRepository(impl: com.example.foodhub.data.local.PointsRepositoryImpl): com.example.foodhub.domain.repository.PointsRepository = impl

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.stripe.com/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideStripeService(retrofit: Retrofit): StripeApiService {
        return retrofit.create(StripeApiService::class.java)
    }
}