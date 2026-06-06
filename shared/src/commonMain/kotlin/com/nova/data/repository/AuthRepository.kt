package com.nova.data.repository

import com.nova.domain.model.User
import com.nova.shared.db.NovaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(private val database: NovaDatabase) {

    private val queries = database.novaDatabaseQueries

    suspend fun register(username: String, password: String): Result<User> =
        withContext(Dispatchers.Default) {
            runCatching {
                val existing = queries.getUserByUsername(username).executeAsOneOrNull()
                if (existing != null) error("Username already exists")

                val hash = simpleHash(password)
                val now = getCurrentIsoDate()
                queries.insertUser(username, hash, now)
                val id = queries.lastInsertRowId().executeAsOne()
                User(id = id, username = username, createdAt = now)
            }
        }

    suspend fun login(username: String, password: String): Result<User> =
        withContext(Dispatchers.Default) {
            runCatching {
                val dbUser = queries.getUserByUsername(username).executeAsOneOrNull()
                    ?: error("User not found")
                if (dbUser.password_hash != simpleHash(password)) error("Wrong password")
                User(id = dbUser.id, username = dbUser.username, createdAt = dbUser.created_at)
            }
        }

    private fun simpleHash(input: String): String {
        var hash = 0L
        for (ch in input) hash = hash * 31 + ch.code
        return hash.toString(16)
    }
}

expect fun getCurrentIsoDate(): String
