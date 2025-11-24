package com.example.iprcoroutine.utils

interface Logger {
    fun d(tag: String, msg: String)
    fun i(tag: String, msg: String)
    fun e(tag: String, msg: String)
}