package com.example.iprcoroutine.data.datasource

import com.example.iprcoroutine.data.model.Article

interface BackupDataSource {
    suspend fun getArticles(): List<Article>
}