package com.example.storagelab_s75499

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DbHelper(ctx: Context) : SQLiteOpenHelper(ctx, "school.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        Log.d("LAB", "onCreate called")
        db.execSQL(
            "CREATE TABLE students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, email TEXT, phone TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.d("LAB", "onUpgrade $oldVersion -> $newVersion")
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE students ADD COLUMN phone TEXT")
        }
    }
}
