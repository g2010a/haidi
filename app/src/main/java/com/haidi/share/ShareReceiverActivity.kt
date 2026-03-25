package com.haidi.share

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.haidi.R
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

/**
 * Activity that receives share intents from other apps.
 * 
 * This activity handles ACTION_SEND and ACTION_SEND_MULTIPLE intents
 * for text and images, displaying the intent content as a text dump.
 */
@AndroidEntryPoint
class ShareReceiverActivity : ComponentActivity() {
    
    private val viewModel: ShareViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Process the incoming intent
        processIntent(intent)
        
        setContent {
            ShareScreen(
                viewModel = viewModel,
                onBack = { finish() }
            )
        }
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        processIntent(intent)
    }
    
    private fun processIntent(intent: Intent) {
        Timber.d("Processing intent: action=${intent.action}, type=${intent.type}")
        
        val content = extractSharedContent(intent)
        viewModel.setSharedContent(content)
        
        Timber.d("Extracted content: action=${content.action}, mimeType=${content.mimeType}, " +
                 "extras=${content.extras.size}, clipDataUris=${content.clipDataUris.size}")
    }
}

/**
 * Composable screen that displays the shared content as a text dump.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareScreen(
    viewModel: ShareViewModel,
    onBack: () -> Unit
) {
    val sharedContent by viewModel.sharedContent.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.intent_dump_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (sharedContent.action.isEmpty()) {
                // No content
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_content),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Display intent content
                IntentContentDump(content = sharedContent)
            }
        }
    }
}

/**
 * Composable that displays the intent content in a formatted text dump.
 */
@Composable
fun IntentContentDump(content: SharedContent) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Action section
        ContentSection(
            label = stringResource(R.string.action_label),
            value = content.action
        )
        
        // MIME Type section
        ContentSection(
            label = stringResource(R.string.mime_type_label),
            value = content.mimeType ?: "none"
        )
        
        // Data URI section
        ContentSection(
            label = stringResource(R.string.data_uri_label),
            value = content.dataUri?.toString() ?: "none"
        )
        
        // Extras section
        if (content.extras.isNotEmpty()) {
            SectionHeader(label = stringResource(R.string.extras_label))
            content.extras.forEach { (key, value) ->
                KeyValueRow(key = key, value = value?.toString() ?: "null")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        // Clip Data URIs section
        if (content.clipDataUris.isNotEmpty()) {
            SectionHeader(label = stringResource(R.string.clip_data_label))
            content.clipDataUris.forEachIndexed { index, uri ->
                KeyValueRow(key = "[$index]", value = uri.toString())
            }
        }
    }
}

@Composable
fun SectionHeader(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun ContentSection(
    label: String,
    value: String
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(8.dp)
        )
    }
}

@Composable
fun KeyValueRow(
    key: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = "$key:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
