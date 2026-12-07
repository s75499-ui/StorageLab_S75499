package com.example.storagelab_s75499

import android.database.CursorIndexOutOfBoundsException
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75499.databinding.ActivityTask8Binding

class Task8Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask8Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask8Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnLoop.setOnClickListener {
            b.tvOutput.text = ""
            db.rawQuery("SELECT id, name, email FROM students ORDER BY id", null).use { c ->
                show("Looping over ${c.count} rows:")
                while (c.moveToNext()) {
                    show("Row ${c.position}: id=${c.getInt(0)}, name=${c.getString(1)}, email=${c.getString(2)}")
                }
            }
        }

        b.btnTrace.setOnClickListener {
            b.tvOutput.text = ""
            db.rawQuery("SELECT id, name, email FROM students ORDER BY id", null).use { c ->
                show("Initial pos: ${c.position}, isBeforeFirst: ${c.isBeforeFirst}")
                while (c.moveToNext()) {
                    show("Moved to pos ${c.position}: ${c.getString(1)}")
                }
                show("Final pos: ${c.position}, isAfterLast: ${c.isAfterLast}")
            }
        }

        b.btnCrash.setOnClickListener {
            b.tvOutput.text = ""
            db.rawQuery("SELECT id, name FROM students ORDER BY id", null).use { c ->
                show("Attempting to read cursor before calling moveToNext()...")
                try {
                    val name = c.getString(1)
                    show("Read: $name")
                } catch (e: CursorIndexOutOfBoundsException) {
                    show("Caught Exception: ${e.message}")
                } catch (e: Exception) {
                    show("Exception: ${e.message}")
                }
            }
        }

        b.btnSearch.setOnClickListener {
            b.tvOutput.text = ""
            val query = b.etSearch.text.toString().trim()
            db.rawQuery("SELECT id, name, email FROM students WHERE name LIKE ? ORDER BY name", arrayOf("%$query%")).use { c ->
                val list = mutableListOf<String>()
                show("Found ${c.count} matching student(s):")
                while (c.moveToNext()) {
                    val info = "${c.getInt(0)}: ${c.getString(1)} (${c.getString(2)})"
                    show(" - $info")
                    list.add(info)
                }
                b.lvStudents.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, list)
            }
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}
