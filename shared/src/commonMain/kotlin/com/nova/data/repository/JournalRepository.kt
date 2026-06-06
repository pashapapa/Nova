package com.nova.data.repository

import com.nova.domain.model.JournalEntry
import com.nova.shared.db.NovaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class JournalRepository(private val database: NovaDatabase) {

    private val queries = database.novaDatabaseQueries

    suspend fun getEntries(userId: Long): List<JournalEntry> =
        withContext(Dispatchers.Default) {
            queries.getJournalEntriesByUser(userId).executeAsList().map { row ->
                JournalEntry(
                    id = row.id,
                    userId = row.user_id,
                    title = row.title,
                    content = row.content,
                    date = row.date,
                    imageUrl = row.image_url,
                    latitude = row.latitude,
                    longitude = row.longitude
                )
            }
        }

    suspend fun addEntry(
        userId: Long,
        title: String,
        content: String,
        imageUrl: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): Result<JournalEntry> = withContext(Dispatchers.Default) {
        runCatching {
            val date = getCurrentIsoDate()
            queries.insertJournalEntry(userId, title, content, date, imageUrl, latitude, longitude)
            val id = queries.lastInsertRowId().executeAsOne()
            JournalEntry(id, userId, title, content, date, imageUrl, latitude, longitude)
        }
    }

    suspend fun deleteEntry(entryId: Long) =
        withContext(Dispatchers.Default) {
            queries.deleteJournalEntry(entryId)
        }
}
