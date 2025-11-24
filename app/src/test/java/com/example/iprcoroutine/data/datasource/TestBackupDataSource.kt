package com.example.iprcoroutine.data.datasource

import com.example.iprcoroutine.data.model.Article
import kotlinx.coroutines.delay

class TestBackupDataSource(
    private val delay: Long,
    private val result: List<Article>? = null,
    private val error: Throwable? = null
): BackupDataSource {
    override suspend fun getArticles(): List<Article> {
        delay(delay)
        error?.let { throw it }
        return result ?: emptyList()
    }
}