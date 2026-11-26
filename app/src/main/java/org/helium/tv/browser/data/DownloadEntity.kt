package org.helium.tv.browser.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fileName: String,
    val url: String,
    val filePath: String = "",
    val fileSize: Long = 0,
    val status: String = "completed", // "completed", "downloading", "failed"
    val downloadedAt: Long = System.currentTimeMillis()
)
