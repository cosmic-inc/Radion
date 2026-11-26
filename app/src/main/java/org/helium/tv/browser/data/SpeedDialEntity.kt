package org.helium.tv.browser.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "speed_dial")
data class SpeedDialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val url: String,
    val iconType: String = "custom", // "youtube", "google", "netflix", "github", "reddit", "wikipedia", "custom"
    val orderIndex: Int = 0
)
