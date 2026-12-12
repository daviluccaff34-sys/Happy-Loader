package com.happyloader.host

/**
 * Thin JNI boundary. The native handle owns Runtime, SDK Bridge and ModLoader
 * in that order, so they are destroyed safely in reverse order.
 */
internal class HappyNative {
    external fun nativeCreate(privateModsDirectory: String): Long
    external fun nativeDestroy(handle: Long)
    external fun nativeLoadPackage(handle: Long, packagePath: String, gameVersion: String): String?
    external fun nativeEnableMod(handle: Long, modId: String): String?
    external fun nativeDisableMod(handle: Long, modId: String): String?

    companion object {
        init {
            System.loadLibrary("happy_android_host")
        }
    }
}
