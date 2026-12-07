package com.example.storagelab_s75499

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab_s75499.databinding.ActivityTask11Binding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class Task11Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask11Binding
    private val noteDao by lazy { CampusDb.get(this).noteDao() }
    private val searchQuery = MutableStateFlow("")
    private var currentAttachmentPath: String? = null
    private var currentNotes: List<NoteEntity> = emptyList()

    private fun show(msg: String) {
        b.tvOutput.text = msg
        Log.d("LAB", msg)
    }

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            lifecycleScope.launch {
                val path = withContext(Dispatchers.IO) { copyToPrivate(uri) }
                currentAttachmentPath = path
                show("Saved attachment: $path")
            }
        }
    }

    private val exportDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val topNote = currentNotes.firstOrNull()
        uri?.let { targetUri ->
            lifecycleScope.launch(Dispatchers.IO) {
                contentResolver.openOutputStream(targetUri)?.use { os ->
                    val content = if (topNote != null) {
                        "Title: ${topNote.title}\nCreated: ${topNote.createdAt}\n\n${topNote.body}\n"
                    } else {
                        "No note to export.\n"
                    }
                    os.write(content.toByteArray())
                }
                withContext(Dispatchers.Main) {
                    show("Exported via SAF: $targetUri")
                }
            }
        }
    }

    private fun copyToPrivate(uri: Uri): String {
        val dir = File(filesDir, "attachments").apply { mkdirs() }
        val out = File(dir, "img_${System.currentTimeMillis()}.jpg")
        contentResolver.openInputStream(uri)?.use { input ->
            out.outputStream().use { output -> input.copyTo(output) }
        }
        return out.absolutePath
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask11Binding.inflate(layoutInflater)
        setContentView(b.root)

        lifecycleScope.launch {
            val prefs = dataStore.data.first()
            b.etDisplayName.setText(prefs[Keys.NAME] ?: "")
            b.swDarkMode.isChecked = prefs[Keys.DARK] ?: false
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                searchQuery.flatMapLatest { q -> noteDao.searchByTitle(q) }
                    .collect { notes ->
                        currentNotes = notes
                        b.tvNotesList.text = if (notes.isEmpty()) {
                            "No matching notes"
                        } else {
                            notes.joinToString("\n\n") {
                                "[#${it.id}] ${it.title}\n${it.body}\nAttachment: ${it.attachmentPath ?: "-"}"
                            }
                        }
                    }
            }
        }

        b.etSearchTitle.doAfterTextChanged { text ->
            searchQuery.value = text?.toString().orEmpty()
        }

        b.btnPickPhoto.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        b.btnSaveNote.setOnClickListener {
            val title = b.etTitle.text.toString().trim()
            val bodyText = b.etBody.text.toString().trim()
            val displayName = b.etDisplayName.text.toString().trim()
            val darkEnabled = b.swDarkMode.isChecked

            if (title.isEmpty()) {
                show("Title cannot be empty")
                return@setOnClickListener
            }

            lifecycleScope.launch {
                dataStore.edit { p ->
                    p[Keys.NAME] = displayName
                    p[Keys.DARK] = darkEnabled
                }
                noteDao.insert(
                    NoteEntity(
                        title = title,
                        body = bodyText,
                        createdAt = System.currentTimeMillis(),
                        attachmentPath = currentAttachmentPath
                    )
                )
                currentAttachmentPath = null
                b.etTitle.text.clear()
                b.etBody.text.clear()
                show("Note saved")
            }
        }

        b.btnExportNote.setOnClickListener {
            exportDoc.launch("campus_note.txt")
        }
    }
}
