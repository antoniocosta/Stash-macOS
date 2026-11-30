package android.app

/**
 * Desktop shim for android.app.ActivityManager. macOS keeps no per-app exit-reason
 * ring buffer, so [getHistoricalProcessExitReasons] honestly returns an empty list.
 */
class ActivityManager private constructor() {
    fun getHistoricalProcessExitReasons(packageName: String?, pid: Int, maxNum: Int): MutableList<ApplicationExitInfo> =
        mutableListOf()

    /** macOS never restricts a running app's background work. */
    val isBackgroundRestricted: Boolean get() = false

    /** The process's state. On the desktop the app is its own window: foreground while it runs. */
    class RunningAppProcessInfo {
        @JvmField var importance: Int = IMPORTANCE_FOREGROUND

        companion object {
            const val IMPORTANCE_FOREGROUND = 100
            const val IMPORTANCE_VISIBLE = 200
            const val IMPORTANCE_SERVICE = 300
            const val IMPORTANCE_CACHED = 400
        }
    }

    companion object {
        internal val INSTANCE = ActivityManager()

        @JvmStatic
        fun getMyMemoryState(outState: RunningAppProcessInfo) {
            outState.importance = RunningAppProcessInfo.IMPORTANCE_FOREGROUND
        }
    }
}
