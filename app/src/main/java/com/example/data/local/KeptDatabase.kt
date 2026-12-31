package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.BookmarkEntity
import com.example.data.model.GroceryItemEntity
import com.example.data.model.MealPlanEntity

@Database(
    entities = [
        BookmarkEntity::class,
        MealPlanEntity::class,
        GroceryItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class KeptDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun groceryDao(): GroceryDao

    companion object {
        @Volatile
        private var INSTANCE: KeptDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bookmarks ADD COLUMN platform TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): KeptDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KeptDatabase::class.java,
                    "kept_local_db"
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
