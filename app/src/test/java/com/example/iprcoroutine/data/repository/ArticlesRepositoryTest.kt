package com.example.iprcoroutine.data.repository

import com.example.iprcoroutine.data.datasource.BackupDataSource
import com.example.iprcoroutine.data.datasource.CacheDataSource
import com.example.iprcoroutine.data.datasource.LegacyApiDataSource
import com.example.iprcoroutine.data.datasource.TestBackupDataSource
import com.example.iprcoroutine.data.datasource.TestCacheDataSource
import com.example.iprcoroutine.data.datasource.TestLegacyApiDataSource
import com.example.iprcoroutine.data.model.Article
import com.example.iprcoroutine.utils.LoadResult
import com.example.iprcoroutine.utils.Logger
import com.example.iprcoroutine.utils.TestLogger
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.lang.RuntimeException

class ArticlesRepositoryTest {
    private val articles = listOf(
        Article(
            1,
            "CMV: the image of Trump and Clinton may be fake but it is not AI",
            "Every time it gets posted on r/pics the admins delete it because of 10,000 comments claiming the photo is AI but I see no evidence of it being generated. "
        ),
        Article(2, "a", "b")
    )

    private fun repo(
        cache: CacheDataSource,
        legacy: LegacyApiDataSource,
        backup: BackupDataSource,
        logger: Logger = TestLogger()
    ): ArticleRepository {
        return ArticleRepository(cache, legacy, backup, logger)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `success result from cache`() = runTest {
        val repository = repo(
            cache = TestCacheDataSource(delay = 1000, result = articles),
            legacy = TestLegacyApiDataSource(delay = 2000, result = emptyList(), scope = this),
            backup = TestBackupDataSource(delay = 3000, result = emptyList())
        )

        val deferred = async { repository.getArticles() }

        advanceTimeBy(500)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(600)
        runCurrent()
        assert(deferred.isCompleted)

        val result = deferred.await()
        assert(result is LoadResult.Success)
        assert((result as LoadResult.Success).data == articles)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `empty cache leads to success legacy api`() = runTest {
        val repository = repo(
            cache = TestCacheDataSource(delay = 1000),
            legacy = TestLegacyApiDataSource(delay = 2000, result = articles, scope = this),
            backup = TestBackupDataSource(delay = 3000, result = emptyList()),
        )

        val deferred = async { repository.getArticles() }

        advanceTimeBy(500)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(600)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(2000)
        runCurrent()
        assert(deferred.isCompleted)

        val result = deferred.await()
        assert(result is LoadResult.Success)
        assert((result as LoadResult.Success).data == articles)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `cache error leads to success legacy api`() = runTest {
        val repository = repo(
            cache = TestCacheDataSource(delay = 1000, error = RuntimeException("cache fail")),
            legacy = TestLegacyApiDataSource(delay = 2000, result = articles, scope = this),
            backup = TestBackupDataSource(delay = 3000, result = emptyList())
        )

        val deferred = async { repository.getArticles() }

        advanceTimeBy(500)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(600)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(2000)
        runCurrent()
        assert(deferred.isCompleted)

        val result = deferred.await()
        assert(result is LoadResult.Success)
        assert((result as LoadResult.Success).data == articles)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `cache and api error leads to success backup`() = runTest {
        val repository = repo(
            cache = TestCacheDataSource(delay = 1000, error = RuntimeException("cache fail")),
            legacy = TestLegacyApiDataSource(delay = 2000, error = RuntimeException("api fail"), scope = this),
            backup = TestBackupDataSource(delay = 3000, result = articles)
        )

        val deferred = async { repository.getArticles() }

        advanceTimeBy(500)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(600)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(2000)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(3000)
        runCurrent()
        assert(deferred.isCompleted)

        val result = deferred.await()
        assert(result is LoadResult.Success)
        assert((result as LoadResult.Success).data == articles)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `all data sources fail`() = runTest {

        val backupError = RuntimeException("backup fail")

        val repository = repo(
            cache = TestCacheDataSource(delay = 1000, error = RuntimeException("cache fail")),
            legacy = TestLegacyApiDataSource(delay = 2000, error = RuntimeException("api fail"), scope = this),
            backup = TestBackupDataSource(delay = 3000, error = backupError)
        )

        val deferred = async { repository.getArticles() }

        advanceTimeBy(500)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(600)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(2000)
        runCurrent()
        assert(!deferred.isCompleted)

        advanceTimeBy(3000)
        runCurrent()
        assert(deferred.isCompleted)

        val result = deferred.await()
        assert(result is LoadResult.Error)
        assert((result as LoadResult.Error).throwable == backupError)
    }
}