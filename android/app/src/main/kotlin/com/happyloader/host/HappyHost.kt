package com.happyloader.host

import android.content.Context
import java.io.Closeable
import java.io.File

/**
 * Android-facing owner of one Happy Core instance.
 *
 * Mods are extracted by the native Core into this app's private filesDir.
 * This class does not inject into or modify Geometry Dash yet.
 */
class HappyHost(context: Context, private val gameVersion: String) : Closeable {
    private val native = HappyNative()
    private var handle: Long
    private var closed = false

    init {
        val privateMods = File(context.filesDir, "happy-mods")
        if (!privateMods.exists() && !privateMods.mkdirs()) {
            throw IllegalStateException("Could not create Happy private mod directory.")
        }
        handle = native.nativeCreate(privateMods.absolutePath)
        check(handle != 0L) { "Happy Core could not be initialized." }
    }

    @Synchronized
    fun loadPackage(packageFile: File) {
        checkOpen()
        require(packageFile.isFile) { "The .happy package does not exist." }
        throwIfError(native.nativeLoadPackage(handle, packageFile.absolutePath, gameVersion))
    }

    @Synchronized
    fun enableMod(modId: String) {
        checkOpen()
        throwIfError(native.nativeEnableMod(handle, modId))
    }

    @Synchronized
    fun disableMod(modId: String) {
        checkOpen()
        throwIfError(native.nativeDisableMod(handle, modId))
    }

    @Synchronized
    override fun close() {
        if (!closed) {
            native.nativeDestroy(handle)
            handle = 0L
            closed = true
        }
    }

    private fun checkOpen() {
        check(!closed) { "HappyHost is already closed." }
    }

    private fun throwIfError(error: String?) {
        if (error != null) throw IllegalStateException(error)
    }
}
