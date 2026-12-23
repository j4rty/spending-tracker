package com.spending.data.storage.database

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

data class DefaultCategory(
    val id: Long,
    val name: String,
    val color: Int,
)

object DefaultCategories {

    val LIST = listOf(
        DefaultCategory(id = 1, name = "Еда", color = 0xFFF97BC3.toInt()),
        DefaultCategory(id = 2, name = "Транспорт", color = 0xFF3E8BFF.toInt()),
        DefaultCategory(id = 3, name = "Развлечения", color = 0xFFE9F224.toInt()),
        DefaultCategory(id = 4, name = "Здоровье", color = 0xFF4AE883.toInt()),
        DefaultCategory(id = 5, name = "Другое", color = 0xFFBDBDBD.toInt()),
    )

    class Seeder : RoomDatabase.Callback() {

        // onOpen вызывается и при создании базы, а destructive-миграция onCreate пропускает
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            seed(db)
        }

        private fun seed(db: SupportSQLiteDatabase) {
            LIST.forEach { category ->
                db.execSQL(
                    "INSERT OR IGNORE INTO ${com.spending.data.storage.entities.CategoryDb.TABLE_NAME} " +
                        "(id, name, color, isBuiltIn) VALUES (${category.id}, '${category.name}', ${category.color}, 1)"
                )
            }
        }
    }
}