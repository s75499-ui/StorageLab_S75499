package com.example.storagelab_s75499

import android.Manifest
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75499.databinding.ActivityTask3Binding
import java.io.IOException

class Task3Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask3Binding

    private var pickedImageUri: Uri? = null
    private var lastCopiedName: String = ""
    private var lastCopiedSize: Long = 0L

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    // Step 1: Photo Picker (didaftarkan sebelum STARTED)
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    // Step 2: SAF CreateDocument & OpenDocument
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            try {
                contentResolver.openOutputStream(it)?.use { os ->
                    val content = if (lastCopiedName.isNotEmpty()) {
                        "Copied File: $lastCopiedName\nSize: $lastCopiedSize bytes\n"
                    } else {
                        "Receipt #001\nTotal: RM25.00\n"
                    }
                    os.write(content.toByteArray())
                }
                show("Saved: $it")
            } catch (e: IOException) {
                show("Save error: ${e.message}")
            }
        }
    }

    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val text = contentResolver.openInputStream(it)
                ?.bufferedReader()?.use { r -> r.readText() }
            show(text ?: "Could not be read")
        }
    }

    // Eksport ringkasan salinan gambar ke folder pilihan pengguna melalui SAF
    private val exportSummaryDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                val summary = "File Name: $lastCopiedName\nSize (bytes): $lastCopiedSize\n"
                os.write(summary.toByteArray())
            }
            show("Summary exported to: $it")
        }
    }

    // Step 5: Permintaan kebenaran READ_MEDIA_IMAGES (API 33+)
    private val askPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        show("READ_MEDIA_IMAGES granted = $granted")
        listImages()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("receipt.txt")
        }

        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveBitmapToPictures()
            } else {
                show("Requires Android 10 or higher")
            }
        }

        b.btnQueryMedia.setOnClickListener {
            listImages()
        }

        b.btnPermission.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                askPerm.launch(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                show("READ_MEDIA_IMAGES requires API 33+")
            }
        }

        // Make phase: Copy to gallery + export summary via SAF
        b.btnCopyToGallery.setOnClickListener {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                show("Requires Android 10 or higher")
                return@setOnClickListener
            }
            val srcUri = pickedImageUri
            if (srcUri == null) {
                show("Pick an image first")
                return@setOnClickListener
            }
            val rawName = b.etCopyName.text.toString().trim()
            val baseName = if (rawName.isNotEmpty()) rawName else "copied_${System.currentTimeMillis()}"
            val displayName = if (baseName.endsWith(".jpg", ignoreCase = true) ||
                baseName.endsWith(".png", ignoreCase = true)
            ) baseName else "$baseName.jpg"

            copyPickedImageToGallery(srcUri, displayName)
        }
    }

    // Step 3: Tambah imej ke Pictures/StorageLab melalui MediaStore
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {
        val bmp = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "task3_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/StorageLab")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )
        if (uri == null) {
            show("Failed to create MediaStore entry")
            return
        }

        contentResolver.openOutputStream(uri)?.use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        contentResolver.update(uri, values, null, null)
        show("Saved: $uri")
    }

    // Step 4: Senarai imej yang kelihatan melalui MediaStore
    private fun listImages() {
        val proj = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )
        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            proj,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { c ->
            show("Visible images: ${c.count}")
            val nameIdx = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            var n = 0
            while (c.moveToNext() && n < 5) {
                show(" - ${c.getString(nameIdx)}")
                n++
            }
        }
    }

    // Make phase: Salin bait imej ke Pictures/StorageLab dan eksport ringkasan
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun copyPickedImageToGallery(srcUri: Uri, fileName: String) {
        val mimeType = contentResolver.getType(srcUri) ?: "image/jpeg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/StorageLab")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val destUri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )
        if (destUri == null) {
            show("Failed to create destination MediaStore row")
            return
        }

        var bytesCopied = 0L
        val inputStream = contentResolver.openInputStream(srcUri)
        val outputStream = contentResolver.openOutputStream(destUri)

        if (inputStream == null || outputStream == null) {
            inputStream?.close()
            outputStream?.close()
            contentResolver.delete(destUri, null, null)
            show("Unable to open stream for copy")
            return
        }

        inputStream.use { input ->
            outputStream.use { output ->
                bytesCopied = input.copyTo(output)
            }
        }

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        contentResolver.update(destUri, values, null, null)

        val actualSize = querySize(destUri) ?: bytesCopied
        lastCopiedName = fileName
        lastCopiedSize = actualSize

        show("Copied '$fileName' ($actualSize bytes) to $destUri")
        exportSummaryDoc.launch("${fileName.substringBeforeLast('.')}_summary.txt")
    }

    private fun querySize(uri: Uri): Long? {
        contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.SIZE)
                if (idx != -1 && !c.isNull(idx)) {
                    return c.getLong(idx)
                }
            }
        }
        return null
    }
}