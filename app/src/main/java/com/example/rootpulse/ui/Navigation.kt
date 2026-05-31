package com.example.rootpulse.ui

import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey

@Serializable
sealed class RootPulseRoute : NavKey {
    @Serializable
    data object Dashboard : RootPulseRoute()
    
    @Serializable
    data object DetailedInsights : RootPulseRoute()
}
