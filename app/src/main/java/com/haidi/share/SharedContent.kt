package com.haidi.share

import android.net.Uri
import android.os.Bundle
import android.os.Parcelable

/**
 * Data class representing the content received from a share intent.
 * 
 * This captures all relevant information from an incoming Intent for display
 * and processing, including the action, MIME type, data URI, extras, and clip data.
 */
data class SharedContent(
    val action: String,
    val mimeType: String?,
    val dataUri: Uri?,
    val extras: Map<String, Any?>,
    val clipDataUris: List<Uri>,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        val EMPTY = SharedContent(
            action = "",
            mimeType = null,
            dataUri = null,
            extras = emptyMap(),
            clipDataUris = emptyList()
        )
    }
}

/**
 * Extracts shared content from an Android Intent.
 * 
 * @param intent The incoming Intent to extract content from
 * @return SharedContent containing all extracted data
 */
fun extractSharedContent(intent: android.content.Intent): SharedContent {
    val action = intent.action ?: ""
    val mimeType = intent.type
    val dataUri = intent.data
    
    // Extract extras
    val extras = mutableMapOf<String, Any?>()
    intent.extras?.let { bundle ->
        for (key in bundle.keySet()) {
            val value = bundle.get(key)
            extras[key] = when (value) {
                is Parcelable -> "[Parcelable: ${value::class.simpleName}]"
                is CharSequence -> value.toString()
                else -> value?.toString()
            }
        }
    }
    
    // Extract clip data URIs
    val clipDataUris = mutableListOf<Uri>()
    intent.clipData?.let { clipData ->
        for (i in 0 until clipData.itemCount) {
            clipData.getItemAt(i).uri?.let { uri ->
                clipDataUris.add(uri)
            }
        }
    }
    
    // If no clip data but has data URI, add it
    if (clipDataUris.isEmpty() && dataUri != null) {
        clipDataUris.add(dataUri)
    }
    
    return SharedContent(
        action = action,
        mimeType = mimeType,
        dataUri = dataUri,
        extras = extras,
        clipDataUris = clipDataUris
    )
}

/**
 * Formats the SharedContent as a human-readable text dump.
 */
fun SharedContent.formatAsText(): String {
    val builder = StringBuilder()
    
    builder.appendLine("=== Intent Content ===")
    builder.appendLine()
    
    builder.appendLine("Action: $action")
    builder.appendLine("MIME Type: ${mimeType ?: "none"}")
    builder.appendLine("Data URI: ${dataUri?.toString() ?: "none"}")
    builder.appendLine()
    
    if (extras.isNotEmpty()) {
        builder.appendLine("--- Extras ---")
        extras.forEach { (key, value) ->
            builder.appendLine("  $key: $value")
        }
        builder.appendLine()
    }
    
    if (clipDataUris.isNotEmpty()) {
        builder.appendLine("--- Clip Data URIs ---")
        clipDataUris.forEachIndexed { index, uri ->
            builder.appendLine("  [$index] $uri")
        }
        builder.appendLine()
    }
    
    return builder.toString()
}
