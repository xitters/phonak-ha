package app.phonakbridge

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class OpenRetryTest {
    @Test fun retriesOnceAfterOpeningFails() = runBlocking {
        var attempts = 0
        var retries = 0
        var pauses = 0
        val result = retrySessionOpen(onRetry = { retries++ }, pause = { pauses++ }) {
            if (++attempts == 1) throw AidException("Disconnected (status 133)")
            "connected"
        }
        assertEquals("connected", result)
        assertEquals(2, attempts)
        assertEquals(1, retries)
        assertEquals(1, pauses)
    }

    @Test fun propagatesSecondFailure() = runBlocking {
        var attempts = 0
        try {
            retrySessionOpen(onRetry = {}, pause = {}) {
                attempts++
                throw AidException("Disconnected")
            }
            fail("Expected failure")
        } catch (e: AidException) {
            assertEquals("Disconnected", e.message)
        }
        assertEquals(2, attempts)
    }

    @Test fun cancellationIsNotRetried() = runBlocking {
        var retries = 0
        try {
            retrySessionOpen(onRetry = { retries++ }, pause = {}) {
                throw CancellationException("cancelled")
            }
            fail("Expected cancellation")
        } catch (e: CancellationException) {
            assertEquals(0, retries)
        }
    }
}
