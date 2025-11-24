package com.example.iprcoroutine.data.repository

import com.example.iprcoroutine.data.datasource.BackupDataSource
import com.example.iprcoroutine.data.datasource.CacheDataSource
import com.example.iprcoroutine.data.datasource.LegacyApiDataSource
import com.example.iprcoroutine.data.extensions.getArticlesSuspend
import com.example.iprcoroutine.data.model.Article
import com.example.iprcoroutine.utils.LoadResult
import com.example.iprcoroutine.utils.Logger

class ArticleRepository(
    private val cacheSource: CacheDataSource,
    private val apiSource: LegacyApiDataSource,
    private val backupSource: BackupDataSource,
    private val logger: Logger
) {

    suspend fun getArticles(): LoadResult<List<Article>> {

        try {
            val data = cacheSource.getArticles()
            if (data != null) {
                logger.i(TAG, "Cache gave me $data, return it")
                return LoadResult.Success(data)
            }
            logger.i(TAG, "Cache is empty, check next source")
        } catch (e: Throwable) {
            logger.e(TAG, "Cache error: ${e.message}")
        }

        try {
            val data = apiSource.getArticlesSuspend()
            return LoadResult.Success(data)
        } catch (e: Throwable) {
            logger.e(TAG, "LegacyApi error: ${e.message}")
        }

        return try {
            val data = backupSource.getArticles()
            LoadResult.Success(data)
        } catch (e: Throwable) {
            logger.e(TAG, "Backup error: ${e.message}")
            LoadResult.Error(e)
        }
    }

    companion object {
        const val TAG = "ArticleRepository"
    }
}