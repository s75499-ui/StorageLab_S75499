package com.example.storagelab_s75499

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab_s75499.databinding.ActivityTask5Binding
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException

class Task5Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask5Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        lifecycleScope.launch {
            val initial = dataStore.data
                .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
                .first()
            b.etName.setText(initial[Keys.NAME] ?: "")
            b.etAge.setText((initial[Keys.AGE] ?: 0).toString())
            b.swDark.isChecked = initial[Keys.DARK] ?: false
            when (initial[Keys.FONT_SIZE] ?: 1) {
                0 -> b.rbSmall.isChecked = true
                2 -> b.rbLarge.isChecked = true
                else -> b.rbMedium.isChecked = true
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data
                    .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
                    .map { it[Keys.NAME] ?: "(none yet)" }
                    .collect { currentName ->
                        Log.d("LAB", "collect: $currentName")
                        b.tvLive.text = "Current name: $currentName"
                    }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data
                    .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
                    .collect { prefs ->
                        val isDark = prefs[Keys.DARK] ?: false
                        val fontSize = prefs[Keys.FONT_SIZE] ?: 1
                        AppCompatDelegate.setDefaultNightMode(
                            if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                        )
                        b.tvLive.textSize = when (fontSize) {
                            0 -> 13f
                            2 -> 20f
                            else -> 16f
                        }
                    }
            }
        }

        b.swDark.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                dataStore.edit { it[Keys.DARK] = isChecked }
            }
        }

        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0
            val fontChoice = when {
                b.rbSmall.isChecked -> 0
                b.rbLarge.isChecked -> 2
                else -> 1
            }
            lifecycleScope.launch {
                dataStore.edit { prefs ->
                    prefs[Keys.NAME] = name
                    prefs[Keys.AGE] = age
                    prefs[Keys.DARK] = b.swDark.isChecked
                    prefs[Keys.FONT_SIZE] = fontChoice
                }
                show("Saved: $name, $age, font=$fontChoice")
            }
        }

        b.btnRead.setOnClickListener {
            lifecycleScope.launch {
                val prefs = dataStore.data.first()
                show("Read: ${prefs[Keys.NAME] ?: ""}, ${prefs[Keys.AGE] ?: 0}, font=${prefs[Keys.FONT_SIZE] ?: 1}")
            }
        }
    }
}
