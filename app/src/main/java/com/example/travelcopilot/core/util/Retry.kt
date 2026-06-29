package com.example.travelcopilot.core.util

import kotlinx.coroutines.delay

suspend fun <T> retry(
    times: Int = 3,
    initialDelayMs: Long = 300,
    factor: Double = 2.0,
    block: suspend () -> T
): T {
    var currentDelay = initialDelayMs
    var lastError: Exception? = null

    repeat(times) { attempt ->
        try {
            return block()
        } catch (e: Exception) {
            lastError = e

            if (attempt < times - 1) {
                delay(currentDelay)
                currentDelay = (currentDelay * factor).toLong()
            }
        }
    }

    throw lastError ?: IllegalStateException("Retry failed without exception")
}