package com.example.storagelab_s75499

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab_s75499.databinding.ActivityTask10Binding
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class Task10Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask10Binding
    private val dao by lazy { AppDb.get(this).students() }
    private val courseDao by lazy { AppDb.get(this).courses() }
    private val searchTerm = MutableStateFlow("")

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask10Binding.inflate(layoutInflater)
        setContentView(b.root)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.all().collect { list ->
                    b.tvOutput.text = list.joinToString("\n") {
                        "${it.id} | ${it.name} | ${it.email}"
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                searchTerm.flatMapLatest { q -> dao.search(q) }
                    .collect { matched ->
                        Log.d("LAB", "Live search count: ${matched.size}")
                    }
            }
        }

        b.etSearch.doAfterTextChanged { text ->
            searchTerm.value = text?.toString().orEmpty()
        }

        b.btnInsert.setOnClickListener {
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()
            if (name.isEmpty() || email.isEmpty()) return@setOnClickListener
            lifecycleScope.launch {
                dao.insert(StudentEntity(name = name, email = email))
                courseDao.addOrReplace(CourseEntity("MOB101", "Mobile Dev", 3, "Dr. Amir"))
            }
        }

        b.btnUpdate.setOnClickListener {
            val id = b.etId.text.toString().toIntOrNull() ?: return@setOnClickListener
            lifecycleScope.launch {
                dao.update(StudentEntity(id = id, name = b.etName.text.toString(), email = b.etEmail.text.toString()))
            }
        }

        b.btnDelete.setOnClickListener {
            val id = b.etId.text.toString().toIntOrNull() ?: return@setOnClickListener
            lifecycleScope.launch {
                dao.delete(StudentEntity(id = id, name = "", email = ""))
            }
        }

        b.btnCountMain.setOnClickListener {
            lifecycleScope.launch {
                val total = dao.countNow()
                show("Count via suspend: $total")
            }
        }
    }
}
