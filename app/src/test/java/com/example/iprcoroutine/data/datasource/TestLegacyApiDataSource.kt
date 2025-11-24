package com.example.iprcoroutine.data.datasource

import com.example.iprcoroutine.data.model.Article
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TestLegacyApiDataSource(
    private val delay: Long,
    private val scope: CoroutineScope,
    private val result: List<Article>? = null,
    private val error: Throwable? = null
): LegacyApiDataSource {
    override fun getArticles(callback: (Result<List<Article>>) -> Unit) {
        scope.launch {
            delay(delay)
            when {
                error != null -> callback(Result.failure(error))
                result != null -> callback(Result.success(result))
                else -> callback(Result.success(emptyList()))
            }
        }
    }
}