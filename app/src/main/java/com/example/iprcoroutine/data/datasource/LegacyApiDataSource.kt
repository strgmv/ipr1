package com.example.iprcoroutine.data.datasource

import com.example.iprcoroutine.data.model.Article

interface LegacyApiDataSource {
    fun getArticles(callback: (Result<List<Article>>) -> Unit)
}