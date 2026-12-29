package com.example.zhrebiy

import android.app.Application
import androidx.room.Room
import com.example.zhrebiy.data.AppDatabase

class ZhrebiyApp : Application() {
    private val database by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "zhrebiy.db").build()
    }
    val dao by lazy { database.setDao() }
}
