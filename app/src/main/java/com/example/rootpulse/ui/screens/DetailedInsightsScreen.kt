package com.example.rootpulse.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.rootpulse.detection.DetectionResult
import com.example.rootpulse.detection.Severity
import com.example.rootpulse.ui.theme.RootPulseTheme
import com.example.rootpulse.ui.theme.RootedRed
import com.example.rootpulse.ui.theme.SecureGreen
import com.example.rootpulse.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedInsightsScreen(
    results: List<DetectionResult>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detection Insights", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Summary of security probes performed on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(results) { result ->
                DetectionItem(result)
            }
        }
    }
}

@Composable
fun DetectionItem(result: DetectionResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (result.isDetected) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            }
        ),
        border = if (result.isDetected) {
            AssistChipDefaults.assistChipBorder(enabled = true, borderColor = getSeverityColor(result.severity))
        } else null
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon: ImageVector = if (result.isDetected) {
                when (result.severity) {
                    Severity.CRITICAL -> Icons.Default.Dangerous
                    Severity.HIGH -> Icons.Default.Report
                    Severity.MEDIUM -> Icons.Default.Warning
                    else -> Icons.Default.Info
                }
            } else {
                Icons.Default.CheckCircle
            }

            val iconColor = if (result.isDetected) getSeverityColor(result.severity) else SecureGreen

            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = iconColor
            )

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = result.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }

            Spacer(Modifier.width(8.dp))

            Badge(
                containerColor = if (result.isDetected) getSeverityColor(result.severity) else SecureGreen,
                contentColor = Color.White
            ) {
                Text(
                    text = if (result.isDetected) "Detected" else "Pass",
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun DetailedInsightsPreview() {
    RootPulseTheme {
        DetailedInsightsScreen(
            results = listOf(
                DetectionResult("SU Binary", "Checks for su binary", true, Severity.CRITICAL),
                DetectionResult("Test Keys", "Checks for test keys", false, Severity.NONE),
                DetectionResult("Magisk Manager", "Checks for Magisk app", true, Severity.HIGH),
                DetectionResult("Debuggable", "Checks ro.debuggable", false, Severity.NONE)
            ),
            onBack = {}
        )
    }
}

fun getSeverityColor(severity: Severity): Color {
    return when (severity) {
        Severity.CRITICAL -> RootedRed
        Severity.HIGH -> RootedRed
        Severity.MEDIUM -> WarningAmber
        Severity.LOW -> WarningAmber
        else -> SecureGreen
    }
}
