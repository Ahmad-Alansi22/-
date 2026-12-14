package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlanTaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TaibaPlanDatabase : RoomDatabase() {
    abstract fun planTaskDao(): PlanTaskDao

    companion object {
        @Volatile
        private var INSTANCE: TaibaPlanDatabase? = null

        fun getInstance(context: Context): TaibaPlanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TaibaPlanDatabase::class.java,
                    "taiba_plan_2027.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
