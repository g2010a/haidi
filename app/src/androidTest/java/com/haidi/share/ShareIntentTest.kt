package com.haidi.share

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for share intent handling.
 */
@RunWith(AndroidJUnit4::class)
class ShareIntentTest {
    
    @Test
    fun shareReceiverActivity_isDeclaredInManifest() {
        val context = InstrumentationRegistry.getInstrumentation().context
        val packageManager = context.packageManager
        
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
        }
        
        val activities = packageManager.queryIntentActivities(intent, 0)
        
        assertTrue(
            "ShareReceiverActivity should be registered for ACTION_SEND text/plain",
            activities.any { it.activityInfo.packageName == context.packageName }
        )
    }
    
    @Test
    fun shareReceiverActivity_handlesImageShare() {
        val context = InstrumentationRegistry.getInstrumentation().context
        val packageManager = context.packageManager
        
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
        }
        
        val activities = packageManager.queryIntentActivities(intent, 0)
        
        assertTrue(
            "ShareReceiverActivity should be registered for ACTION_SEND image/*",
            activities.any { it.activityInfo.packageName == context.packageName }
        )
    }
    
    @Test
    fun extractSharedContent_extractsTextCorrectly() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Test content")
        }
        
        val content = extractSharedContent(intent)
        
        assertEquals(Intent.ACTION_SEND, content.action)
        assertEquals("text/plain", content.mimeType)
        assertEquals("Test content", content.extras[Intent.EXTRA_TEXT])
    }
}
