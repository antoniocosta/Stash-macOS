package androidx.core.util

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

/**
 * androidx.core's AtomicFile: writes go to a `.new` file that replaces the base file on
 * [finishWrite] (an atomic rename on APFS), so a crash mid-write leaves the old contents.
 */
class AtomicFile(val baseFile: File) {
    private val newName = File(baseFile.path + ".new")

    @Throws(IOException::class)
    fun startWrite(): FileOutputStream {
        baseFile.parentFile?.mkdirs()
        return FileOutputStream(newName)
    }

    fun finishWrite(str: FileOutputStream?) {
        if (str == null) return
        try {
            str.fd.sync()
            str.close()
            java.nio.file.Files.move(
                newName.toPath(), baseFile.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (e: IOException) {
            failWrite(str)
        }
    }

    fun failWrite(str: FileOutputStream?) {
        if (str == null) return
        runCatching { str.close() }
        newName.delete()
    }

    @Throws(IOException::class)
    fun openRead(): FileInputStream {
        if (newName.exists() && !baseFile.exists()) newName.renameTo(baseFile)
        return FileInputStream(baseFile)
    }

    @Throws(IOException::class)
    fun readFully(): ByteArray = openRead().use { it.readBytes() }

    fun delete() {
        baseFile.delete()
        newName.delete()
    }
}
