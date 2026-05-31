#include <jni.h>
#include <string>
#include <vector>
#include <unistd.h>
#include <sys/stat.h>
#include <sys/system_properties.h>
#include <fstream>
#include <sstream>

#include "../selinux/context_validity_probe.h"
#include "../memory/function_hook_detector.h"
#include "../virtualization/honeypot_traps.h"
#include "../memory/maps_reader.h"

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_example_rootpulse_detection_NativeRootDetector_performNativeChecks(
        JNIEnv* env,
        jobject /* this */) {

    struct Detection {
        std::string name;
        std::string description;
    };

    std::vector<Detection> detections;

    // 1. Check for su binary
    const char* su_paths[] = { "/system/bin/su", "/system/xbin/su", "/sbin/su", "/vendor/bin/su", "/data/local/su" };
    for (const char* path : su_paths) {
        if (access(path, F_OK) == 0) {
            detections.push_back({"Native SU Binary", std::string("Found su binary at: ") + path});
        }
    }

    // 2. Check /proc/self/mounts
    std::ifstream mounts("/proc/self/mounts");
    std::string line;
    if (mounts.is_open()) {
        while (std::getline(mounts, line)) {
            if (line.find("magisk") != std::string::npos || line.find("ksu") != std::string::npos) {
                detections.push_back({"Suspicious Mount", "Detected Magisk/KSU indicator in mounts"});
                break;
            }
        }
        mounts.close();
    }

    // 3. Memory Hook Detection (GOT/PLT)
    auto maps = duckdetector::memory::read_self_maps();
    auto hooks = duckdetector::memory::detect_function_hooks(maps);
    if (hooks.got_plt_hook) {
        detections.push_back({"GOT/PLT Hook", "Native function redirection detected (Possible Frida/LSPosed)"});
    }
    if (hooks.inline_hook) {
        detections.push_back({"Inline Hook", "Native function prologue modification detected"});
    }

    // 4. SELinux Context Check (Quick)
    auto selinux_snapshot = duckdetector::selinux::collect_context_validity_snapshot(env);
    if (selinux_snapshot.bit_pair == "11") {
        detections.push_back({"SELinux Oracle", "KernelSU specific contexts accepted by policy"});
    }

    // Convert to jobjectArray
    jclass detectionClass = env->FindClass("com/example/rootpulse/detection/NativeDetection");
    jmethodID constructor = env->GetMethodID(detectionClass, "<init>", "(Ljava/lang/String;Ljava/lang/String;)V");
    jobjectArray result = env->NewObjectArray(detections.size(), detectionClass, nullptr);

    for (size_t i = 0; i < detections.size(); ++i) {
        jstring name = env->NewStringUTF(detections[i].name.c_str());
        jstring desc = env->NewStringUTF(detections[i].description.c_str());
        jobject obj = env->NewObject(detectionClass, constructor, name, desc);
        env->SetObjectArrayElement(result, i, obj);
        env->DeleteLocalRef(name); env->DeleteLocalRef(desc); env->DeleteLocalRef(obj);
    }
    return result;
}

extern "C" JNIEXPORT jobject JNICALL
Java_com_example_rootpulse_detection_NativeRootDetector_runTimingTrap(JNIEnv* env, jobject /* this */) {
    auto trap = duckdetector::virtualization::run_timing_trap();

    jclass resultClass = env->FindClass("com/example/rootpulse/detection/TrapResult");
    jmethodID constructor = env->GetMethodID(resultClass, "<init>", "(ZLjava/lang/String;)V");

    bool isSuspicious = trap.suspiciousAttempts > 0;
    jstring detail = env->NewStringUTF(trap.detail.c_str());

    return env->NewObject(resultClass, constructor, (jboolean)isSuspicious, detail);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_rootpulse_detection_NativeRootDetector_checkSelinuxContext(JNIEnv* env, jobject /* this */) {
    auto snapshot = duckdetector::selinux::collect_context_validity_snapshot(env);
    return env->NewStringUTF(snapshot.bit_pair.c_str());
}
