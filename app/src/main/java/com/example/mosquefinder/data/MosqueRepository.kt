package com.example.mosquefinder.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class MosqueRepository(private val context: Context) {

    private val dao = MosqueDatabase.getInstance(context).mosqueDao()

    fun observeAll(): Flow<List<Mosque>> = dao.observeAll()

    suspend fun getById(id: Long): Mosque? = dao.getById(id)

    suspend fun save(mosque: Mosque): Long =
        if (mosque.id == 0L) dao.insert(mosque)
        else { dao.update(mosque); mosque.id }

    suspend fun delete(mosque: Mosque) {
        // Remove the associated photo file, if any.
        mosque.photoPath?.let { path -> runCatching { File(path).delete() } }
        dao.delete(mosque)
    }

    /**
     * Copies the picked image into the app's private storage and returns the
     * absolute path. The photo never leaves the device.
     */
    suspend fun savePhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "photos").apply { mkdirs() }
            val dest = File(dir, "mosque_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            dest.absolutePath
        }.getOrNull()
    }
}
