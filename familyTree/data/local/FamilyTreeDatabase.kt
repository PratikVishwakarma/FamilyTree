package com.pratik.learning.familyTree.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pratik.learning.familyTree.data.local.converter.Converters
import com.pratik.learning.familyTree.data.local.dao.FamilyTreeDao
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.data.local.dto.FamilyRelation

@Database(
    entities = [FamilyRelation::class, FamilyMember::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FamilyTreeDatabase : RoomDatabase() {

    abstract fun familyTreeDao(): FamilyTreeDao



    companion object {
        val DATABASE_NAME = "family_tree_db"
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM relations")
                db.execSQL("DELETE FROM members")
            }
        }
//        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
//            override fun migrate(db: SupportSQLiteDatabase) {
//                // Add new columns to existing topics table
//                db.execSQL("ALTER TABLE members ADD COLUMN isNewEntry INTEGER NOT NULL DEFAULT 0")
//                db.execSQL("ALTER TABLE relations ADD COLUMN isNewEntry INTEGER NOT NULL DEFAULT 0")
//            }
//        }
//        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
//            override fun migrate(db: SupportSQLiteDatabase) {
//                // Add new columns to existing topics table
//                db.execSQL("ALTER TABLE relations ADD COLUMN dom TEXT NOT NULL DEFAULT ''")
//            }
//        }
    }

}