package com.nattwoo.alertavecinal.data.remote

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.tasks.await
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Sube las fotos de evidencia a Cloud Storage for Firebase. */
@Singleton
class FirebaseStorageDataSource @Inject constructor(
    private val storage: FirebaseStorage,
) {
    /** Sube la foto ya comprimida a incidents/{uid}/{reportId}.jpg y regresa su URL de descarga. */
    suspend fun uploadPhoto(authorId: String, reportId: String, file: File): String {
        val ref = storage.reference.child("incidents/$authorId/$reportId.jpg")
        val metadata = StorageMetadata.Builder().setContentType("image/jpeg").build()
        ref.putFile(Uri.fromFile(file), metadata).await()
        return ref.downloadUrl.await().toString()
    }

    /** Borra la foto de un reporte. Si ya no existe, no pasa nada. */
    suspend fun deletePhoto(authorId: String, reportId: String) {
        runCatching { storage.reference.child("incidents/$authorId/$reportId.jpg").delete().await() }
    }
}
