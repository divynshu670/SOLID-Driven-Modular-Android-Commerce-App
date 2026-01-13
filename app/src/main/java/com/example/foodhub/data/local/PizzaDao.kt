package com.example.foodhub.data.local


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PizzaDao {
    @Query("SELECT * FROM pizzas")
    suspend fun getAllPizzas(): List<PizzaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pizzas: List<PizzaEntity>)
}