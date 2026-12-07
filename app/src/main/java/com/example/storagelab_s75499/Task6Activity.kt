package com.example.storagelab_s75499

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75499.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask6Binding
    private var db: SQLiteDatabase? = null

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun getOrOpenDb(): SQLiteDatabase {
        val current = db
        return if (current != null && current.isOpen) {
            current
        } else {
            openOrCreateDatabase("school", MODE_PRIVATE, null).also { db = it }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        db = openOrCreateDatabase("school", MODE_PRIVATE, null)

        b.btnCreate.setOnClickListener {
            val database = getOrOpenDb()
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS students (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, email TEXT)"
            )
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS courses (" +
                        "code TEXT PRIMARY KEY, title TEXT, credit INTEGER)"
            )
            show("Tables students and courses are ready")
        }

        b.btnInsert.setOnClickListener {
            val database = getOrOpenDb()
            database.beginTransaction()
            try {
                database.execSQL("INSERT INTO students (name, email) VALUES ('Bart', 'bart@fox.com')")
                database.execSQL("INSERT INTO students (name, email) VALUES ('Milhouse', 'milhouse@fox.com')")
                database.execSQL("INSERT INTO students (name, email) VALUES ('Lisa', 'lisa@fox.com')")
                database.execSQL("INSERT INTO students (name, email) VALUES ('Ralph', 'ralph@fox.com')")
                database.setTransactionSuccessful()
                show("4 student rows inserted")
            } finally {
                database.endTransaction()
            }

            database.execSQL("INSERT OR IGNORE INTO courses (code, title, credit) VALUES ('CSC101', 'Intro to CS', 3)")
            database.execSQL("INSERT OR IGNORE INTO courses (code, title, credit) VALUES ('MAT201', 'Discrete Math', 3)")
            database.execSQL("INSERT OR IGNORE INTO courses (code, title, credit) VALUES ('PRJ401', 'Capstone', 6)")
            database.rawQuery("SELECT COUNT(*) FROM courses WHERE credit = ?", arrayOf("3")).use { c ->
                if (c.moveToFirst()) show("Courses with 3 credits: ${c.getInt(0)}")
            }
        }

        b.btnCount.setOnClickListener {
            val database = getOrOpenDb()
            try {
                database.rawQuery("SELECT COUNT(*) FROM students", null).use { c ->
                    if (c.moveToFirst()) show("Row count: ${c.getInt(0)}")
                }
            } catch (e: SQLiteException) {
                show("Error counting rows: ${e.message}")
            }
        }

        b.btnBad.setOnClickListener {
            val database = getOrOpenDb()
            try {
                val badSql = String.format("%s TABLE X (id INTEGER)", "CREAT")
                database.execSQL(badSql)
            } catch (e: SQLiteException) {
                show("SQLiteException: ${e.message}")
            }
        }

        b.btnDrop.setOnClickListener {
            db?.close()
            db = null
            val deleted = deleteDatabase("school")
            show("deleteDatabase('school') -> $deleted")
        }
    }

    override fun onDestroy() {
        db?.close()
        super.onDestroy()
    }
}
