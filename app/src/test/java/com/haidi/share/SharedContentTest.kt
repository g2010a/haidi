package com.haidi.share

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

/**
 * Unit tests for SharedContent extraction logic.
 */
class SharedContentTest {
    
    @Nested
    @DisplayName("extractSharedContent")
    inner class ExtractSharedContent {
        
        @Test
        @DisplayName("extracts action from intent")
        fun extractsActionFromIntent() {
            val intent = Intent(Intent.ACTION_SEND)
            
            val content = extractSharedContent(intent)
            
            assertEquals(Intent.ACTION_SEND, content.action)
        }
        
        @Test
        @DisplayName("extracts MIME type from intent")
        fun extractsMimeTypeFromIntent() {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
            }
            
            val content = extractSharedContent(intent)
            
            assertEquals("text/plain", content.mimeType)
        }
        
        @Test
        @DisplayName("extracts data URI from intent")
        fun extractsDataUriFromIntent() {
            val uri = Uri.parse("content://test/image.jpg")
            val intent = Intent(Intent.ACTION_SEND).apply {
                data = uri
            }
            
            val content = extractSharedContent(intent)
            
            assertEquals(uri, content.dataUri)
        }
        
        @Test
        @DisplayName("extracts text extra from intent")
        fun extractsTextExtraFromIntent() {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Hello World")
            }
            
            val content = extractSharedContent(intent)
            
            assertEquals("Hello World", content.extras[Intent.EXTRA_TEXT])
        }
        
        @Test
        @DisplayName("extracts subject extra from intent")
        fun extractsSubjectExtraFromIntent() {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Test Subject")
            }
            
            val content = extractSharedContent(intent)
            
            assertEquals("Test Subject", content.extras[Intent.EXTRA_SUBJECT])
        }
        
        @Test
        @DisplayName("extracts clip data URIs from intent")
        fun extractsClipDataUrisFromIntent() {
            val uri1 = Uri.parse("content://test/image1.jpg")
            val uri2 = Uri.parse("content://test/image2.jpg")
            val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/*"
                clipData = ClipData.newRawUri(null, uri1).apply {
                    addItem(ClipData.Item(uri2))
                }
            }
            
            val content = extractSharedContent(intent)
            
            assertEquals(2, content.clipDataUris.size)
            assertTrue(content.clipDataUris.contains(uri1))
            assertTrue(content.clipDataUris.contains(uri2))
        }
        
        @Test
        @DisplayName("returns empty content for null action")
        fun returnsEmptyContentForNullAction() {
            val intent = Intent()
            
            val content = extractSharedContent(intent)
            
            assertEquals("", content.action)
        }
        
        @Test
        @DisplayName("returns empty extras map when no extras")
        fun returnsEmptyExtrasMapWhenNoExtras() {
            val intent = Intent(Intent.ACTION_SEND)
            
            val content = extractSharedContent(intent)
            
            assertTrue(content.extras.isEmpty())
        }
    }
    
    @Nested
    @DisplayName("formatAsText")
    inner class FormatAsText {
        
        @Test
        @DisplayName("includes action in formatted text")
        fun includesActionInFormattedText() {
            val content = SharedContent(
                action = Intent.ACTION_SEND,
                mimeType = null,
                dataUri = null,
                extras = emptyMap(),
                clipDataUris = emptyList()
            )
            
            val formatted = content.formatAsText()
            
            assertTrue(formatted.contains("Action: ${Intent.ACTION_SEND}"))
        }
        
        @Test
        @DisplayName("includes MIME type in formatted text")
        fun includesMimeTypeInFormattedText() {
            val content = SharedContent(
                action = Intent.ACTION_SEND,
                mimeType = "text/plain",
                dataUri = null,
                extras = emptyMap(),
                clipDataUris = emptyList()
            )
            
            val formatted = content.formatAsText()
            
            assertTrue(formatted.contains("MIME Type: text/plain"))
        }
        
        @Test
        @DisplayName("includes extras in formatted text")
        fun includesExtrasInFormattedText() {
            val content = SharedContent(
                action = Intent.ACTION_SEND,
                mimeType = "text/plain",
                dataUri = null,
                extras = mapOf(Intent.EXTRA_TEXT to "Hello"),
                clipDataUris = emptyList()
            )
            
            val formatted = content.formatAsText()
            
            assertTrue(formatted.contains(Intent.EXTRA_TEXT))
            assertTrue(formatted.contains("Hello"))
        }
    }
    
    @Nested
    @DisplayName("SharedContent.EMPTY")
    inner class EmptyContent {
        
        @Test
        @DisplayName("has empty action")
        fun hasEmptyAction() {
            assertEquals("", SharedContent.EMPTY.action)
        }
        
        @Test
        @DisplayName("has null MIME type")
        fun hasNullMimeType() {
            assertNull(SharedContent.EMPTY.mimeType)
        }
        
        @Test
        @DisplayName("has empty extras")
        fun hasEmptyExtras() {
            assertTrue(SharedContent.EMPTY.extras.isEmpty())
        }
    }
}
