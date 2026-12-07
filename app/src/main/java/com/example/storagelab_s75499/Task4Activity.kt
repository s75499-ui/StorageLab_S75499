package com.example.storagelab_s75499

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.storagelab_s75499.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask4Binding
    private val prefs by lazy { getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        val count = prefs.getInt("open_count", 0) + 1
        prefs.edit { putInt("open_count", count) }
        b.tvOpenCount.text = "Opened count: $count"

        val remember = prefs.getBoolean("remember_me", false)
        b.cbRemember.isChecked = remember
        if (remember) {
            b.etName.setText(prefs.getString("saved_username", ""))
        }

        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0
            val isRemembered = b.cbRemember.isChecked

            prefs.edit {
                putString("name", name)
                putInt("age", age)
                putBoolean("dark", true)
                putBoolean("remember_me", isRemembered)
                if (isRemembered) {
                    putString("saved_username", name)
                } else {
                    remove("saved_username")
                }
            }
            show("Saved (apply): name=$name, age=$age, remember=$isRemembered")
        }

        b.btnCommit.setOnClickListener {
            val ok = prefs.edit()
                .putString("name", b.etName.text.toString())
                .commit()
            show("commit succeeded = $ok")
        }

        b.btnLoad.setOnClickListener {
            val name = prefs.getString("name", "")
            val age = prefs.getInt("age", 0)
            show("Loaded: name=$name, age=$age")
            prefs.all.forEach { (k, v) ->
                show(" - $k = $v (${v?.javaClass?.simpleName})")
            }
        }

        b.btnClear.setOnClickListener {
            prefs.edit {
                remove("age")
                clear()
            }
            show("Preferences cleared")
        }
    }
}
