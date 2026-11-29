package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.local.converter.EstateTypeConverters
import com.example.data.local.dao.ClientDao
import com.example.data.local.dao.DealDao
import com.example.data.local.dao.PropertyDao
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DealEntity
import com.example.data.local.entity.PropertyEntity

@Database(
  entities = [
    PropertyEntity::class,
    ClientEntity::class,
    DealEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(EstateTypeConverters::class)
abstract class EstateDatabase : RoomDatabase() {

  abstract fun propertyDao(): PropertyDao

  abstract fun clientDao(): ClientDao

  abstract fun dealDao(): DealDao

  companion object {
    private const val DATABASE_NAME = "estate_pro.db"

    @Volatile
    private var instance: EstateDatabase? = null

    fun getInstance(context: Context): EstateDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          EstateDatabase::class.java,
          DATABASE_NAME,
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { instance = it }
      }
    }
  }
}
