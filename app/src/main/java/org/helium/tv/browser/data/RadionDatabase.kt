package org.helium.tv.browser.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BookmarkEntity::class,
        SpeedDialEntity::class,
        HistoryEntity::class,
        DownloadEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RadionDatabase : RoomDatabase() {

    abstract fun bookmarkDao(): BookmarkDao
    abstract fun speedDialDao(): SpeedDialDao
    abstract fun historyDao(): HistoryDao
    abstract fun downloadDao(): DownloadDao

    companion object {
        @Volatile
        private var instance: RadionDatabase? = null

        fun getInstance(context: Context): RadionDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RadionDatabase::class.java,
                    "radion_browser.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Seed default Speed Dial cards
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    getInstance(context).speedDialDao().insertAll(
                                        listOf(
                                            SpeedDialEntity(
                                                title = "YouTube",
                                                url = "https://www.youtube.com",
                                                iconType = "youtube",
                                                orderIndex = 0
                                            ),
                                            SpeedDialEntity(
                                                title = "Google",
                                                url = "https://www.google.com",
                                                iconType = "google",
                                                orderIndex = 1
                                            ),
                                            SpeedDialEntity(
                                                title = "Netflix",
                                                url = "https://www.netflix.com",
                                                iconType = "netflix",
                                                orderIndex = 2
                                            ),
                                            SpeedDialEntity(
                                                title = "GitHub",
                                                url = "https://github.com",
                                                iconType = "github",
                                                orderIndex = 3
                                            ),
                                            SpeedDialEntity(
                                                title = "Reddit",
                                                url = "https://www.reddit.com",
                                                iconType = "reddit",
                                                orderIndex = 4
                                            ),
                                            SpeedDialEntity(
                                                title = "Wikipedia",
                                                url = "https://www.wikipedia.org",
                                                iconType = "wikipedia",
                                                orderIndex = 5
                                            )
                                        )
                                    )
                                } catch (ignored: Throwable) {}
                            }
                        }
                    })
                    .build()
                    .also { instance = it }
            }
        }
    }
}
