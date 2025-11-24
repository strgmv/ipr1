package com.example.iprcoroutine.data.extensions

import com.example.iprcoroutine.data.datasource.LegacyApiDataSource
import com.example.iprcoroutine.data.model.Article
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

suspend fun LegacyApiDataSource.getArticlesSuspend(): List<Article> =
    suspendCancellableCoroutine { cont ->
        getArticles { result ->
            result
                .onSuccess {
                    cont.resume(it)
                }
                .onFailure {
                    cont.resumeWithException(it)
                }
        }
    }