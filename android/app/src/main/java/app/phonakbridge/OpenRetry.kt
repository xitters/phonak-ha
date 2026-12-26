package app.phonakbridge

import kotlinx.coroutines.delay

/** Retry a failed session opening once. The caller must close the failed session. */
internal suspend fun <T> retrySessionOpen(
    onRetry: (AidException) -> Unit,
    pause: suspend () -> Unit = { delay(1200) },
    open: suspend () -> T,
): T {
    return try {
        open()
    } catch (e: AidException) {
        onRetry(e)
        pause()
        open()
    }
}
