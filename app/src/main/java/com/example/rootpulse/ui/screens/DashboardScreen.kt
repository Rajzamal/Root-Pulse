package com.example.rootpulse.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.rootpulse.detection.RootVerdict
import com.example.rootpulse.ui.theme.RootPulseTheme
import com.example.rootpulse.ui.theme.RootedRed
import com.example.rootpulse.ui.theme.SecureGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    verdict: RootVerdict?,
    isScanning: Boolean,
    onRescan: () -> Unit,
    onViewDetails: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("RootPulse", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            StatusIndicator(verdict, isScanning)

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onRescan,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isScanning,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("RE-SCAN DEVICE", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onViewDetails,
                modifier = Modifier.fillMaxWidth(),
                enabled = verdict != null && !isScanning,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Icon(Icons.Default.Info, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("VIEW DETAILED INSIGHTS", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatusIndicator(verdict: RootVerdict?, isScanning: Boolean) {
    val isRooted = verdict?.isRooted ?: false
    val statusColor by animateColorAsState(
        targetValue = when {
            isScanning -> MaterialTheme.colorScheme.outline
            isRooted -> RootedRed
            verdict != null -> SecureGreen
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "statusColor"
    )

    val scale by animateFloatAsState(
        targetValue = if (isScanning) 0.95f else 1.0f,
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .scale(scale),
        shape = RoundedCornerShape(48.dp),
        colors = CardDefaults.cardColors(containerColor = statusColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val icon: ImageVector = when {
                    isScanning -> Icons.Default.Refresh
                    isRooted -> Icons.Default.Warning
                    else -> Icons.Default.Security
                }

                Icon(
                    imageVector = icon,
                    contentDescription = if (isScanning) "Scanning" else if (isRooted) "Device is Rooted" else "Device is Secure",
                    modifier = Modifier.size(120.dp),
                    tint = Color.White
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = when {
                        isScanning -> "SCANNING..."
                        isRooted -> "ROOTED"
                        verdict != null -> "SECURE"
                        else -> "READY"
                    },
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                if (verdict != null && !isScanning) {
                    Text(
                        text = if (isRooted) "Integrity Compromised" else "System is Protected",
                        fontSize = 18.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun DashboardPreviewSecure() {
    RootPulseTheme {
        DashboardScreen(
            verdict = RootVerdict(isRooted = false, results = emptyList()),
            isScanning = false,
            onRescan = {},
            onViewDetails = {}
        )
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun DashboardPreviewRooted() {
    RootPulseTheme {
        DashboardScreen(
            verdict = RootVerdict(isRooted = true, results = emptyList()),
            isScanning = false,
            onRescan = {},
            onViewDetails = {}
        )
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun DashboardPreviewScanning() {
    RootPulseTheme {
        DashboardScreen(
            verdict = null,
            isScanning = true,
            onRescan = {},
            onViewDetails = {}
        )
    }
}
