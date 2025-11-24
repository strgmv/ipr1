package com.example.iprcoroutine.data.datasource

import com.example.iprcoroutine.data.model.Article

interface CacheDataSource {
    suspend fun getArticles(): List<Article>?
}