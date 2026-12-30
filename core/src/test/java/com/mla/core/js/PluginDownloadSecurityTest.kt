package com.mla.core.js

import com.mla.core.js.network.httpRequestRaw
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginDownloadSecurityTest {
    @Test
    fun onlyConfiguredDefaultRepositoryReceivesDefaultPriority() {
        assertTrue(isOfficialEuthopiarRepo("https://raw.githubusercontent.com/N4chtF4ust/Plugins/master/manifest.json"))
        assertFalse(isOfficialEuthopiarRepo("https://example.com/N4chtF4ust/Plugins/master/manifest.json"))
    }

    @Test
    fun rejectsRepositoryPathsThatEscapePluginDirectory() {
        for (value in listOf("", ".", "..", "../settings", "/absolute", "nested/file", "nested\\file", "repo:plugin")) {
            assertFalse(value, isSafePluginPathComponent(value))
        }
        assertTrue(isSafePluginPathComponent("movie-provider_1"))
        assertTrue(isSafePluginPathComponent("repo_1234"))
    }

    @Test
    fun rejectsCleartextPluginDownloadBeforeConnecting() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                httpRequestRaw("GET", "http://127.0.0.1/manifest.json", emptyMap(), "", true, requireHttps = true)
            }
        }
    }
}
