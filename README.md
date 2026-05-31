# RootPulse 🛡️

**RootPulse** is a high-performance, security-focused Android application designed to provide definitive root detection and device integrity verification. By leveraging both high-level system checks and low-level native probes, RootPulse identifies root access even when obfuscated by advanced hiding tools like Magisk, KernelSU, or APatch.

---

## ✨ Features

### 🔍 Multi-Layer Root Detection
Scans for standard and hidden SU binaries, identifies known root management packages, and audits system build tags (e.g., `test-keys`) to provide a comprehensive integrity status.

### 🛡️ SELinux Context Oracle
A native kernel-level probe that identifies hidden system modifications (like KernelSU/APatch) by auditing the live SELinux policy and context validity.

### 🔑 Hardware-Backed TEE Attestation
Utilizes the Android KeyStore and Trusted Execution Environment (TEE) to cryptographically verify device integrity and check bootloader status via certificate chain validation.

### 🧠 Native Memory Hook Audit
Executes low-level C++ probes to scan the **Global Offset Table (GOT)** and **Procedure Linkage Table (PLT)** for unauthorized function redirections used by instrumentation tools like Frida or LSPosed.

### 🕸️ Stealth Sandbox Detection
Employs high-precision **Assembly-level timing traps** to identify if the application is executing within a virtualized or sandboxed environment designed to deceive standard security checks.

### 📱 Modern Material 3 Experience
- **Vibrant Dashboard**: An energetic Indigo and Teal theme with a real-time status indicator.
- **Adaptive Layout**: Fully responsive design using **Compose Material Adaptive**, ensuring a seamless experience across phones, foldables, and tablets.
- **Navigation 3**: Built on the latest state-driven navigation architecture for Compose.
- **Full Edge-to-Edge**: An immersive, immersive UI that utilizes the entire display.

---

## 🛠️ Technical Stack

- **Primary Language**: Kotlin & Coroutines
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Navigation**: Jetpack Navigation 3
- **Native Layer**: Android NDK (C++, ASM)
- **Concurrency**: Kotlin Coroutines

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug or newer
- Android SDK 35+
- Android NDK 28+
- A device running Android 10 (API 29) or higher

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/Rajzamal/Root-Pulse.git
   ```
2. Open the project in Android Studio.
3. Sync Project with Gradle Files.
4. Build and deploy to your device.

---

## 📄 License
This project is licensed under the Apache License 2.0.

---

## 🤝 Contributing
Contributions are welcome! If you find a bug or have a feature request, please open an issue or submit a pull request.

Developed with ❤️ for the Android Security Community.
