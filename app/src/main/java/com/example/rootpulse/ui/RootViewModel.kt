package com.example.rootpulse.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rootpulse.detection.RootDetectionManager
import com.example.rootpulse.detection.RootVerdict
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RootViewModel(application: Application) : AndroidViewModel(application) {
    private val rootDetectionManager = RootDetectionManager(application)

    private val _verdict = MutableStateFlow<RootVerdict?>(null)
    val verdict: StateFlow<RootVerdict?> = _verdict.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    init {
        performScan()
    }

    fun performScan() {
        viewModelScope.launch {
            _isScanning.value = true
            // Simulate some delay for "vibrancy" and feedback
            kotlinx.coroutines.delay(1000)
            _verdict.value = rootDetectionManager.performFullAudit()
            _isScanning.value = false
        }
    }
}
