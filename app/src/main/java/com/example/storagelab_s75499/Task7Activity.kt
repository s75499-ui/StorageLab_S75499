package com.example.storagelab_s75499

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75499.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask7Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun listAllAndCount() {
        b.tvOutput.text = ""
        db.rawQuery("SELECT id, name, email FROM students ORDER BY id", null).use { c ->
            show("--- Total rows: ${c.count} ---")
            while (c.moveToNext()) {
                show("${c.getInt(0)} | ${c.getString(1)} | ${c.getString(2)}")
            }
        }
    }

    private fun emailAlreadyExists(email: String): Boolean {
        db.rawQuery("SELECT id FROM students WHERE email = ?", arrayOf(email)).use { c ->
            return c.moveToFirst()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnInsert.setOnClickListener {
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()
            if (name.isEmpty() || !email.contains("@")) {
                show("Invalid input: name required and email must contain @")
                return@setOnClickListener
            }
            if (emailAlreadyExists(email)) {
                show("Email already exists: $email")
                return@setOnClickListener
            }
            val cv = ContentValues().apply {
                put("name", name)
                put("email", email)
            }
            val rowId = db.insert("students", null, cv)
            show(if (rowId == -1L) "Insert failed" else "New row, id = $rowId")
            listAllAndCount()
        }

        b.btnList.setOnClickListener {
            listAllAndCount()
        }

        b.btnUpdate.setOnClickListener {
            val idStr = b.etId.text.toString().trim()
            val email = b.etEmail.text.toString().trim()
            if (idStr.isEmpty()) return@setOnClickListener
            val cv = ContentValues().apply { put("email", email) }
            val n = db.update("students", cv, "id = ?", arrayOf(idStr))
            show("$n rows updated")
            listAllAndCount()
        }

        b.btnDelete.setOnClickListener {
            val idStr = b.etId.text.toString().trim()
            if (idStr.isEmpty()) return@setOnClickListener
            AlertDialog.Builder(this)
                .setTitle("Confirm Delete")
                .setMessage("Delete student with id = $idStr?")
                .setPositiveButton("Delete") { _, _ ->
                    val n = db.delete("students", "id = ?", arrayOf(idStr))
                    show("$n rows deleted")
                    listAllAndCount()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        b.btnSearchUnsafe.setOnClickListener {
            val q = b.etName.text.toString()
            db.rawQuery("SELECT id, name FROM students WHERE name = '$q'", null).use { c ->
                show("[unsafe] ${c.count} results")
            }
        }

        b.btnSearchSafe.setOnClickListener {
            val q = b.etName.text.toString()
            db.rawQuery("SELECT id, name FROM students WHERE name = ?", arrayOf(q)).use { c ->
                show("[safe] ${c.count} results")
            }
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}
