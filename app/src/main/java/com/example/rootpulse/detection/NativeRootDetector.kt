package com.example.rootpulse.detection

class NativeRootDetector {
    companion object {
        init {
            System.loadLibrary("native-lib")
        }
    }

    external fun performNativeChecks(): Array<NativeDetection>

    external fun runTimingTrap(): TrapResult
    
    external fun checkSelinuxContext(): String?
}

data class NativeDetection(
    val name: String,
    val description: String
)

data class TrapResult(
    val isSuspicious: Boolean,
    val detail: String
)
