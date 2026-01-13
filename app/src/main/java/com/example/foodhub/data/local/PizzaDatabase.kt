package com.example.foodhub.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PizzaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PizzaDatabase : RoomDatabase() {
    abstract fun pizzaDao(): PizzaDao
}