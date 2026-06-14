package com.gameteract.app.domain.repository

import android.net.Uri

/**
 * Repository for handling file uploads and storage operations.
 */
interface StorageRepository {
    /**
     * Uploads an image to Supabase Storage and returns the public URL.
     * @param uid The user ID to associate the image with.
     * @param uri The local URI of the image to upload.
     * @return The public URL for the uploaded image.
     */
    suspend fun uploadProfilePicture(uid: String, uri: Uri): Result<String>
}
