package com.example.zhrebiy.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SetEntity::class, OptionEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun setDao(): SetDao
}
