package com.gameteract.app.data.supabase

import android.content.Context
import android.net.Uri
import com.gameteract.app.domain.repository.StorageRepository
import io.github.jan.supabase.storage.storage
import java.util.UUID

/**
 * Supabase Storage implementation of [StorageRepository].
 * Uploads profile pictures to the 'avatars' bucket and returns public URLs.
 */
class SupabaseStorageRepository(
    private val context: Context
) : StorageRepository {

    private val client = GameteractSupabase.client

    override suspend fun uploadProfilePicture(uid: String, uri: Uri): Result<String> {
        return try {
            val fileName = UUID.randomUUID().toString()
            val path = "$uid/$fileName"

            // Compress the image before uploading
            val compressedUri = com.gameteract.app.util.ImageUtils.compressImage(context, uri) ?: uri

            // Read the file bytes from the (compressed) content URI
            val inputStream = context.contentResolver.openInputStream(compressedUri)
                ?: return Result.failure(Exception("Could not open file"))
            val bytes = inputStream.use { it.readBytes() }

            // Upload to the avatars bucket
            val bucket = client.storage.from(SupabaseConstants.BUCKET_AVATARS)
            bucket.upload(path, bytes)

            // Get the public URL
            val publicUrl = bucket.publicUrl(path)

            Result.success(publicUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
