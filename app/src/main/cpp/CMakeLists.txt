cmake_minimum_required(VERSION 3.22.1)

project("rootpulse" LANGUAGES C CXX ASM)

# Includes
include_directories(
    .
    selinux
    memory
    virtualization
    common
)

# Common utility files
set(COMMON_SOURCES
    common/codec.cpp
    common/io_utils.cpp
)

# Feature sources
set(SELINUX_SOURCES
    selinux/context_validity_probe.cpp
)

set(MEMORY_SOURCES
    memory/codec.cpp
    memory/maps_reader.cpp
    memory/function_hook_detector.cpp
)

set(VIRTUALIZATION_SOURCES
    virtualization/honeypot_traps.cpp
)

if(CMAKE_ANDROID_ARCH_ABI STREQUAL "arm64-v8a")
    set(ASM_SOURCES
        asm/arm64/tee_timer_arm64.S
        asm/arm64/syscall_fastpath.S
        asm/arm64/virtualization_traps.S
    )
endif()

add_library(
        native-lib
        SHARED
        native-lib.cpp
        ${COMMON_SOURCES}
        ${SELINUX_SOURCES}
        ${MEMORY_SOURCES}
        ${VIRTUALIZATION_SOURCES}
        ${ASM_SOURCES}
)

find_library(
        log-lib
        log)

target_link_libraries(
        native-lib
        ${log-lib})
