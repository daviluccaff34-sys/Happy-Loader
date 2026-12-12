package org.cocos2dx.lib

import android.app.Activity
import android.content.Context
import android.content.res.AssetManager
import android.os.Process

/**
 * Minimal Android bridge expected by Geometry Dash's Cocos2d-x JNI layer.
 * This is Happy Loader-owned glue; it does not depend on Geode.
 */
object Cocos2dxHelper {
    private var assets: AssetManager? = null
    private var writablePath: String = ""
    private var activity: Activity? = null

    @JvmStatic external fun nativeSetApkPath(path: String)
    @JvmStatic private external fun nativeSetEditTextDialogResult(bytes: ByteArray)

    @JvmStatic fun init(context: Context, owner: Activity) {
        assets = context.assets
        writablePath = context.filesDir.absolutePath + "/geometry-dash/"
        activity = owner
        java.io.File(writablePath).mkdirs()
    }

    @JvmStatic fun getAssetManager(): AssetManager? = assets
    @JvmStatic fun getCocos2dxWritablePath(): String = writablePath
    @JvmStatic fun getDPI(): Int = activity?.resources?.displayMetrics?.densityDpi ?: 160
    @JvmStatic fun terminateProcess() = Process.killProcess(Process.myPid())
    @JvmStatic fun showDialog(title: String, message: String) {
        activity?.runOnUiThread {
            android.app.AlertDialog.Builder(activity)
                .setTitle(title).setMessage(message).setPositiveButton("OK", null).show()
        }
    }
    @JvmStatic fun enableAccelerometer() {}
    @JvmStatic fun disableAccelerometer() {}
    @JvmStatic fun setAccelerometerInterval(interval: Float) {}
    @JvmStatic fun onResume() {}
    @JvmStatic fun onPause() {}

    fun clear() {
        activity = null
        assets = null
    }
}