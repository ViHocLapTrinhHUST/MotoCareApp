package com.example.myapplication.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object ImageStorage {
    /**
     * Copies a picked photo URI into app-private storage so it stays readable
     * across app restarts without fragile URI permissions.
     */
    fun copyUriToInternalStorage(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "moto_photos").apply { mkdirs() }
            val dest = File(dir, "img_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            dest.absolutePath
        }.getOrNull()
    }
}
