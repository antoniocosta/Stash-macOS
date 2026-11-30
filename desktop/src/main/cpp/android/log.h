// Desktop stand-in for the NDK's <android/log.h>, for upstream's native code built for macOS
// (core/media/src/main/cpp, see desktop/build.gradle.kts buildTuningLibrary). Logs go to stderr.
#pragma once

#include <cstdarg>
#include <cstdio>

enum android_LogPriority {
    ANDROID_LOG_UNKNOWN = 0,
    ANDROID_LOG_DEFAULT,
    ANDROID_LOG_VERBOSE,
    ANDROID_LOG_DEBUG,
    ANDROID_LOG_INFO,
    ANDROID_LOG_WARN,
    ANDROID_LOG_ERROR,
    ANDROID_LOG_FATAL,
    ANDROID_LOG_SILENT,
};

static inline int __android_log_print(int prio, const char *tag, const char *fmt, ...) {
    static const char kLevels[] = "??VDIWEFS";
    std::fprintf(stderr, "%c/%s: ", (prio >= 0 && prio <= ANDROID_LOG_SILENT) ? kLevels[prio] : '?', tag);
    va_list args;
    va_start(args, fmt);
    int n = std::vfprintf(stderr, fmt, args);
    va_end(args);
    std::fputc('\n', stderr);
    return n;
}
