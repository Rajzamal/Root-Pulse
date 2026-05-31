package com.example.rootpulse.detection

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.example.rootpulse.attestation.AttestationManager
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

class RootDetectionManager(private val context: Context) {

    private val nativeDetector = NativeRootDetector()
    private val attestationManager = AttestationManager()

    fun performFullAudit(): RootVerdict {
        val results = mutableListOf<DetectionResult>()

        // 1. High-Level Checks
        results.add(checkTestKeys())
        results.addAll(checkSuBinaryPaths())
        results.addAll(checkRootPackages())
        results.addAll(checkSystemProperties())

        // 2. Hardware Attestation
        results.add(checkHardwareAttestation())

        // 3. Native Probes (including new memory and virtualization checks)
        results.addAll(performNativeChecks())
        results.add(runVirtualizationTrap())
        results.add(checkSelinuxOracle())

        // Filter out NONE severity or non-detected if needed, but we want all results for "Details"
        val isRooted = results.any { it.isDetected && it.severity != Severity.NONE }

        return RootVerdict(isRooted, results)
    }

    private fun checkTestKeys(): DetectionResult {
        val tags = Build.TAGS
        val isDetected = tags != null && tags.contains("test-keys")
        return DetectionResult(
            name = "Test Keys",
            description = "Checks if the build tags contain 'test-keys', which usually indicates a custom ROM.",
            isDetected = isDetected,
            severity = if (isDetected) Severity.MEDIUM else Severity.NONE
        )
    }

    private fun checkSuBinaryPaths(): List<DetectionResult> {
        val paths = arrayOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/usr/bin/su",
            "/vendor/bin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )
        return paths.map { path ->
            val file = File(path)
            val isDetected = file.exists()
            DetectionResult(
                name = "SU Binary Path: $path",
                description = "Checks for the existence of the 'su' binary at $path.",
                isDetected = isDetected,
                severity = if (isDetected) Severity.CRITICAL else Severity.NONE
            )
        }
    }

    private fun checkRootPackages(): List<DetectionResult> {
        val rootPackages = arrayOf(
            "com.topjohnwu.magisk" to "Magisk Manager",
            "com.noshufou.android.su" to "Superuser",
            "com.thirdparty.superuser" to "Superuser",
            "eu.chainfire.supersu" to "SuperSU",
            "com.koushikdutta.superuser" to "Superuser",
            "com.zacharee1.systemuituner" to "SystemUI Tuner",
            "com.amaze.filemanager" to "Amaze File Manager (Root)",
            "com.joeykrim.rootcheck" to "Root Checker"
        )
        val pm = context.packageManager
        return rootPackages.map { (pkg, label) ->
            val isDetected = try {
                pm.getPackageInfo(pkg, 0)
                true
            } catch (e: PackageManager.NameNotFoundException) {
                false
            }
            DetectionResult(
                name = "Root App: $label",
                description = "Checks if $label ($pkg) is installed.",
                isDetected = isDetected,
                severity = if (isDetected) Severity.HIGH else Severity.NONE
            )
        }
    }

    private fun checkSystemProperties(): List<DetectionResult> {
        val props = mutableListOf<DetectionResult>()
        
        // ro.debuggable
        val debuggable = getSystemProperty("ro.debuggable")
        props.add(DetectionResult(
            name = "System Property: ro.debuggable",
            description = "Checks if the system is debuggable (ro.debuggable=1).",
            isDetected = debuggable == "1",
            severity = if (debuggable == "1") Severity.HIGH else Severity.NONE
        ))

        // ro.secure
        val secure = getSystemProperty("ro.secure")
        props.add(DetectionResult(
            name = "System Property: ro.secure",
            description = "Checks if the system is secure (ro.secure=1).",
            isDetected = secure == "0",
            severity = if (secure == "0") Severity.HIGH else Severity.NONE
        ))

        // ro.build.type
        val buildType = getSystemProperty("ro.build.type")
        props.add(DetectionResult(
            name = "System Property: ro.build.type",
            description = "Checks if the build type is suspicious (userdebug or eng).",
            isDetected = buildType == "userdebug" || buildType == "eng",
            severity = if (buildType == "userdebug" || buildType == "eng") Severity.MEDIUM else Severity.NONE
        ))

        return props
    }

    private fun checkHardwareAttestation(): DetectionResult {
        val result = attestationManager.checkAttestation()
        return DetectionResult(
            name = "KeyStore Attestation",
            description = "Checks if a hardware-backed key can be generated with a challenge.",
            isDetected = !result.isSuccess,
            severity = if (!result.isSuccess) Severity.HIGH else Severity.NONE
        )
    }

    private fun runVirtualizationTrap(): DetectionResult {
        val result = try {
            nativeDetector.runTimingTrap()
        } catch (e: Exception) {
            null
        }
        val isSuspicious = result?.isSuspicious ?: false
        return DetectionResult(
            name = "Virtualization Trap",
            description = "Uses a timing-based trap to detect if the app is running in a VM/Sandbox.",
            isDetected = isSuspicious,
            severity = if (isSuspicious) Severity.HIGH else Severity.NONE
        )
    }

    private fun checkSelinuxOracle(): DetectionResult {
        val bitPair = try {
            nativeDetector.checkSelinuxContext()
        } catch (e: Exception) {
            null
        }
        val isDetected = bitPair == "11"
        return DetectionResult(
            name = "SELinux Context Oracle",
            description = "Checks if KSU-specific SELinux contexts are accepted by the live policy.",
            isDetected = isDetected,
            severity = if (isDetected) Severity.CRITICAL else Severity.NONE
        )
    }

    private fun performNativeChecks(): List<DetectionResult> {
        return try {
            nativeDetector.performNativeChecks().map { native ->
                DetectionResult(
                    name = native.name,
                    description = native.description,
                    isDetected = true,
                    severity = Severity.HIGH
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun getSystemProperty(propName: String): String? {
        var line: String? = null
        var reader: BufferedReader? = null
        try {
            val process = Runtime.getRuntime().exec("getprop $propName")
            reader = BufferedReader(InputStreamReader(process.inputStream))
            line = reader.readLine()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            reader?.close()
        }
        return line
    }
}
