package com.example.iprcoroutine.utils

import java.util.Collections.emptyList

class TestLogger: Logger {
    val messages: MutableList<LogMessage> = mutableListOf()

    override fun d(tag: String, msg: String) {
        messages.add(
            LogMessage(
                LogLevel.d,
                tag,
                msg
            )
        )
    }

    override fun i(tag: String, msg: String) {
        messages.add(
            LogMessage(
                LogLevel.i,
                tag,
                msg
            )
        )
    }

    override fun e(tag: String, msg: String) {
        messages.add(
            LogMessage(
                LogLevel.e,
                tag,
                msg
            )
        )
    }


}

data class LogMessage(
    val level: LogLevel,
    val tag: String,
    val msg: String
)

enum class LogLevel {
    e, i, d
}