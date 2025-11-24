package com.example.iprcoroutine.utils

sealed interface LoadResult<out T> {
    data class Success<T>(val data: T): LoadResult<T>
    data class Error(val throwable: Throwable) : LoadResult<Nothing>
}