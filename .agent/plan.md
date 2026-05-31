# Project Plan

Integrate advanced security features from 'Duck-Detector-Refactoring-master' into the existing 'RootPulse' application. These features include SELinux policy audits, native memory hook scanning (GOT/PLT), hardware-backed KeyStore attestation, and sandbox detection via timing traps. Maintain the vibrant Material 3 UI and adaptive layouts.

## Project Brief

# Project Brief: RootPulse

RootPulse is a high-performance, security-focused Android application designed to provide definitive root detection and device integrity verification. By leveraging both high-level system checks and low-level native probes, RootPulse identifies root access even when obfuscated by advanced hiding tools like Magisk, KernelSU, or APatch.

## Features

*   **Unified Integrity Dashboard**: A high-vibrancy Material 3 status indicator that provides an immediate "Secure" or "Compromised" verdict by aggregating results from software checks, native probes, and hardware attestation.
*   **Advanced Native Probe Engine**: Executes robust C++ logic to scan for hidden SU binaries, mount namespace anomalies, and performs GOT/PLT native memory hook auditing to detect instrumentation.
*   **Kernel & SELinux Oracle**: Validates SELinux policy integrity and context validity to identify stealthy kernel-level modifications used by modern rooting solutions like KernelSU.
*   **Hardware-Backed TEE Attestation**: Performs certificate chain validation via the Android KeyStore and Trusted Execution Environment (TEE) to provide cryptographic proof of device integrity.
*   **Stealth & Sandbox Analysis**: Detects sophisticated environment tampering through virtualization checks, timing traps, and signal handler enumeration to identify debugging or instrumentation.

## High-Level Technical Stack

*   **Kotlin & Coroutines**: Core language and asynchronous framework for managing complex detection sequences without UI blocking.
*   **Jetpack Compose**: Modern declarative UI framework utilizing Material Design 3.
*   **Jetpack Navigation 3**: State-driven navigation architecture for seamless transitions between the dashboard and audit details.
*   **Compose Material Adaptive**: Implementation of adaptive layouts for consistent experiences across handsets, foldables, and large screens.
*   **Android NDK (C++)**: Low-level integration for native memory auditing and direct system calls.

## Implementation Steps

### Task_1_Native_Integration: Integrate native C++ detection logic from 'C:\Users\Raj-Zamal\Desktop\CustomTool\Android-Native-Root-Detector-main'. Set up CMake, copy native source files, and establish the JNI bridge between Kotlin and C++.
- **Status:** COMPLETED
- **Updates:** Integrated native C++ detection logic from the reference repository.
- **Acceptance Criteria:**
  - C++ source files copied and integrated
  - CMakeLists.txt configured and linked in build.gradle
  - JNI bridge methods successfully defined and compiled

### Task_2_Root_Detection_Logic: Implement the multi-layered root detection engine in Kotlin. Integrate high-level system checks (test-keys, su binary paths, package checks) and low-level native probes via JNI. Implement environment tampering audits for system properties.
- **Status:** COMPLETED
- **Updates:** Implemented the multi-layered root detection engine.
- **Acceptance Criteria:**
  - Kotlin detection service implemented
  - Native probes return accurate results via JNI
  - System property audit logic functional
  - Aggregated detection model created for UI consumption

### Task_3_UI_and_Navigation: Build the Material 3 UI using Jetpack Compose and Navigation 3. Create the multi-layer Root Dashboard with a vibrant status indicator and a Detailed Detection Insights screen. Implement full Edge-to-Edge display.
- **Status:** COMPLETED
- **Updates:** Built the Material 3 UI using Jetpack Compose and Navigation 3.
- **Acceptance Criteria:**
  - Vibrant Root Dashboard implemented
  - Detailed report screen shows breakdown of checks
  - Navigation 3 transitions working
  - Full Edge-to-Edge display support verified

### Task_4_Adaptive_Theming_and_Assets: Implement Material 3 adaptive layouts for responsiveness. Apply a vibrant, energetic color scheme using Material Color Utilities. Create and set an adaptive app icon for 'RootPulse'.
- **Status:** COMPLETED
- **Updates:** Implemented Material 3 adaptive layouts and vibrant theming.
- **Acceptance Criteria:**
  - Adaptive layout supports different screen sizes
  - Vibrant M3 color scheme and dynamic theming applied
  - Adaptive app icon implemented and visible

### Task_5_Run_and_Verify: Perform a final build and run the application. Verify all detection methods (Native and Kotlin) work correctly, the app is stable, and the UI matches Material Design 3 guidelines.
- **Status:** COMPLETED
- **Updates:** Performed final build and verification.
- **Acceptance Criteria:**
  - Project builds successfully
  - App does not crash
  - All root detection methods functional
  - Existing tests pass
  - Critic_agent confirms stability and UI fidelity

### Task_6_Advanced_Security_Integration: Integrate advanced security features from 'Duck-Detector-Refactoring-master'. Implement SELinux policy audits, native memory hook scanning (GOT/PLT) in C++, hardware-backed KeyStore attestation, and sandbox detection via timing traps. Update the Root Dashboard to include these new integrity checks.
- **Status:** COMPLETED
- **Updates:** Integrated advanced security features from 'Duck-Detector-Refactoring-master'.
- **Acceptance Criteria:**
  - SELinux policy audit logic implemented
  - GOT/PLT memory hook scanning active in native layer
  - Hardware-backed KeyStore attestation functional
  - Timing trap sandbox detection working
  - Dashboard UI updated with new security insights

### Task_7_Final_Run_and_Verify: Perform a final build and run the application. Verify the stability of the integrated advanced security features, confirm no regressions in existing root detection, and ensure the UI remains Material 3 compliant and vibrant.
- **Status:** COMPLETED
- **Updates:** Final verification performed on a non-rooted device.
- App builds and launches successfully.
- Correctly identifies non-rooted status with a vibrant "SECURE" verdict.
- All advanced security probes (KeyStore Attestation, Virtualization Traps, SELinux Oracle, Memory Hooks) are functional and reporting correctly on a clean device.
- Stability confirmed: no crashes during intensive native/assembly scans.
- UI Fidelity: Material 3 compliant, vibrant theme, and full Edge-to-Edge display verified.
- Adaptive layout is functional.
- **Acceptance Criteria:**
  - Project builds successfully
  - App does not crash during scans
  - All detection methods functional (Root + Advanced Security)
  - Existing tests pass
  - Critic_agent confirms stability and UI fidelity
- **Duration:** N/A

