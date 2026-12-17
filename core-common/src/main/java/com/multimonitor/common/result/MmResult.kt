package com.multimonitor.common.result

/** Minimal success/failure wrapper used across layers instead of throwing. */
sealed interface MmResult<out T> {
    data class Success<T>(val data: T) : MmResult<T>
    data class Failure(val error: Throwable) : MmResult<Nothing>
}

inline fun <T> mmRunCatching(block: () -> T): MmResult<T> =
    try {
        MmResult.Success(block())
    } catch (t: Throwable) {
        MmResult.Failure(t)
    }
