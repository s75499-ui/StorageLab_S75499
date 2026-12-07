package com.example.storagelab_s75499

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75499.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Write to internal storage (MODE_PRIVATE)
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()
            openFileOutput("note.txt", MODE_PRIVATE).use {
                it.write(text.toByteArray())
            }
            // Modification A (append with timestamp):
            // openFileOutput("note.txt", MODE_APPEND).use {
            //     it.write("${System.currentTimeMillis()}: $text\n".toByteArray())
            // }
            show("Written: $text")
        }

        // Read from internal storage (Modification B: numbered lines via BufferedReader)
        b.btnRead.setOnClickListener {
            try {
                openFileInput("note.txt").bufferedReader().use { br ->
                    var n = 1
                    br.forEachLine { line ->
                        show("${n++}. $line")
                    }
                }
            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // Inspect paths and file metadata
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")
            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // Write to cacheDir
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt").writeText("temporary data")
            show("Written to cacheDir: ${File(cacheDir, "temp.txt").absolutePath}")
        }

        // Write to external app-specific storage after checking MEDIA_MOUNTED
        b.btnExternal.setOnClickListener {
            if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
                val dir = getExternalFilesDir(null)
                if (dir != null) {
                    val file = File(dir, "ext.txt")
                    file.writeText("external app-specific data")
                    show("Written to: ${file.absolutePath}")
                } else {
                    show("External app-specific directory is null")
                }
            } else {
                show("External storage is not available")
            }
        }

        // Modification C: Read res/raw/sample.txt with Scanner
        b.btnRaw.setOnClickListener {
            resources.openRawResource(R.raw.sample).use { inputStream ->
                Scanner(inputStream).use { sc ->
                    while (sc.hasNextLine()) {
                        show(sc.nextLine())
                    }
                }
            }
        }

        // Make phase: List files in filesDir
        b.btnListFiles.setOnClickListener {
            val files = fileList()
            if (files.isEmpty()) {
                show("No files in filesDir")
            } else {
                show("Files (${files.size}): ${files.joinToString(", ")}")
            }
        }

        // Make phase: Delete named file safely
        b.btnDeleteFile.setOnClickListener {
            val name = b.etFileName.text.toString().trim()
            if (name.isEmpty()) {
                show("Error: file name cannot be blank")
                return@setOnClickListener
            }
            val deleted = deleteFile(name)
            show("Delete '$name' -> $deleted")
        }
    }
}