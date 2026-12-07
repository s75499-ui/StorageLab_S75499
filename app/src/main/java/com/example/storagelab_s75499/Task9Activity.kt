package com.example.storagelab_s75499

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75499.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask9Binding
    private var db: SQLiteDatabase? = null

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun openDb(): SQLiteDatabase {
        return db?.takeIf { it.isOpen }
            ?: openOrCreateDatabase("import_demo", MODE_PRIVATE, null).also { db = it }
    }

    private fun importSql(database: SQLiteDatabase, resId: Int): Int {
        var count = 0
        val sb = StringBuilder()
        Scanner(resources.openRawResource(resId)).use { scan ->
            while (scan.hasNextLine()) {
                val line = scan.nextLine()
                val trimmed = line.trim()
                if (trimmed.isEmpty() || trimmed.startsWith("--")) continue
                sb.append(line).append("\n")
                if (sb.toString().trim().endsWith(";")) {
                    database.execSQL(sb.toString())
                    count++
                    sb.clear()
                }
            }
        }
        return count
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)

        db = openOrCreateDatabase("import_demo", MODE_PRIVATE, null)

        b.btnImport.setOnClickListener {
            val database = openDb()
            database.beginTransaction()
            try {
                val n = importSql(database, R.raw.school_seed)
                database.setTransactionSuccessful()
                show("$n statements executed")
            } catch (e: SQLException) {
                show("Import cancelled: ${e.message}")
            } finally {
                database.endTransaction()
            }
        }

        b.btnList.setOnClickListener {
            val database = openDb()
            database.rawQuery("SELECT code, title, credit FROM courses", null).use { c ->
                show("--- ${c.count} courses ---")
                while (c.moveToNext()) {
                    show("${c.getString(0)} | ${c.getString(1)} | ${c.getInt(2)}")
                }
            }
            database.rawQuery("SELECT COUNT(*) FROM lecturers", null).use { c ->
                if (c.moveToFirst()) show("Lecturers count: ${c.getInt(0)}")
            }
        }

        b.btnReset.setOnClickListener {
            db?.close()
            db = null
            deleteDatabase("import_demo")
            val database = openDb()
            database.beginTransaction()
            try {
                val n = importSql(database, R.raw.school_seed)
                database.setTransactionSuccessful()
                show("Reset complete: $n statements imported")
            } finally {
                database.endTransaction()
            }
        }
    }

    override fun onDestroy() {
        db?.close()
        super.onDestroy()
    }
}
