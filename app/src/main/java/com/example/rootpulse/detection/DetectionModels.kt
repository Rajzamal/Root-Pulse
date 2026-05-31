package com.example.rootpulse.detection

enum class Severity {
    NONE, LOW, MEDIUM, HIGH, CRITICAL
}

data class DetectionResult(
    val name: String,
    val description: String,
    val isDetected: Boolean,
    val severity: Severity
)

data class RootVerdict(
    val isRooted: Boolean,
    val results: List<DetectionResult>
)
