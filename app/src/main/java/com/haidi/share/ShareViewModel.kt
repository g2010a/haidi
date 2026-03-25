package com.haidi.share

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * ViewModel for handling shared content state.
 * 
 * This ViewModel manages the state of received share intents and prepares
 * them for display and eventual model processing.
 */
@HiltViewModel
class ShareViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _sharedContent = MutableStateFlow<SharedContent>(SharedContent.EMPTY)
    val sharedContent: StateFlow<SharedContent> = _sharedContent.asStateFlow()
    
    /**
     * Updates the shared content from an incoming intent.
     */
    fun setSharedContent(content: SharedContent) {
        _sharedContent.value = content
    }
    
    /**
     * Clears the current shared content.
     */
    fun clearContent() {
        _sharedContent.value = SharedContent.EMPTY
    }
}
