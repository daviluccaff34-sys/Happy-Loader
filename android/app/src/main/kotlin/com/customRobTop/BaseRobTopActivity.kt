package com.customRobTop

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import org.cocos2dx.lib.Cocos2dxGLSurfaceView
import java.lang.ref.WeakReference
import java.util.UUID

/**
 * Happy's Android compatibility surface for the RobTop JNI callbacks.
 * Optional platform services intentionally return safe defaults.
 */
@Suppress("unused", "UNUSED_PARAMETER")
object BaseRobTopActivity {
    const val KEYBOARD_INPUT_MULTILINE = 1
    const val KEYBOARD_INPUT_PASSWORD = 2
    const val KEYBOARD_INPUT_NUMERIC = 4
    var blockBackButton = false
    var curKeyboardInputFlags = 0
    var isPaused = false
    var me: WeakReference<Activity> = WeakReference(null)
    private var keyboardActive = false
    private var resumeSound = true

    @JvmStatic fun setCurrentActivity(activity: Activity) { me = WeakReference(activity) }
    @JvmStatic fun getUserID(): String {
        val id = me.get()?.contentResolver?.let {
            Settings.Secure.getString(it, Settings.Secure.ANDROID_ID)
        } ?: UUID.randomUUID().toString()
        return UUID.nameUUIDFromBytes(id.toByteArray()).toString()
    }
    @JvmStatic fun isNetworkAvailable(): Boolean {
        val context = me.get() ?: return false
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val caps = manager.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }
    @JvmStatic fun openURL(url: String) {
        me.get()?.runOnUiThread {
            runCatching { me.get()?.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        }
    }
    @JvmStatic fun copyToClipboard(value: String) {
        val context = me.get() ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("text", value))
    }
    @JvmStatic fun getClipboardString(): String {
        val context = me.get() ?: return ""
        val clip = (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip
        return if (clip != null && clip.itemCount > 0) clip.getItemAt(0).coerceToText(context).toString() else ""
    }
    @JvmStatic fun sendMail(subject: String, body: String, to: String) {
        val context = me.get() ?: return
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$to"))
            .putExtra(Intent.EXTRA_SUBJECT, subject).putExtra(Intent.EXTRA_TEXT, body)
        runCatching { context.startActivity(intent) }
    }
    @JvmStatic fun shouldResumeSound(): Boolean = resumeSound
    @JvmStatic fun setKeyboardState(value: Boolean) { keyboardActive = value }
    @JvmStatic fun onToggleKeyboard() {
        if (keyboardActive) Cocos2dxGLSurfaceView.openIMEKeyboard()
        else Cocos2dxGLSurfaceView.closeIMEKeyboard()
    }
    @JvmStatic fun loadingFinished() {}
    @JvmStatic fun getDeviceRefreshRate(): Float {
        val activity = me.get() ?: return 60f
        if (android.os.Build.VERSION.SDK_INT >= 30) return activity.display?.refreshRate ?: 60f
        @Suppress("DEPRECATION")
        return activity.windowManager.defaultDisplay.refreshRate
    }
    @JvmStatic fun setupEveryplay() {}
    @JvmStatic fun isEveryplaySupported() = false
    @JvmStatic fun isRecordingSupported() = false
    @JvmStatic fun isRecordingPaused() = false
    @JvmStatic fun isRecording() = false
    @JvmStatic fun startRecording() {}
    @JvmStatic fun stopRecording() {}
    @JvmStatic fun resumeRecording() {}
    @JvmStatic fun pauseRecording() {}
    @JvmStatic fun playLastRecording() {}
    @JvmStatic fun showEveryplay() {}
    @JvmStatic fun setEveryplayMetadata(levelID: String, levelName: String) {}
    @JvmStatic fun onNativePause() {}
    @JvmStatic fun onNativeResume() {}
    @JvmStatic fun gameServicesIsSignedIn() = false
    @JvmStatic fun gameServicesSignIn() {}
    @JvmStatic fun gameServicesSignOut() {}
    @JvmStatic fun unlockAchievement(id: String) {}
    @JvmStatic fun showAchievements() {}
    @JvmStatic fun enableBanner() {}
    @JvmStatic fun disableBanner() {}
    @JvmStatic fun showInterstitial() {}
    @JvmStatic fun cacheInterstitial() {}
    @JvmStatic fun hasCachedInterstitial() = false
    @JvmStatic fun showRewardedVideo() {}
    @JvmStatic fun cacheRewardedVideo() {}
    @JvmStatic fun hasCachedRewardedVideo() = false
    @JvmStatic fun queueRefreshBanner() {}
    @JvmStatic fun enableBannerNoRefresh() {}
    @JvmStatic fun tryShowRateDialog(appName: String) {}
    @JvmStatic fun openAppPage() {}
    @JvmStatic fun setKeyboardInputFlags(flags: Int) { curKeyboardInputFlags = flags }
    @JvmStatic fun pickImportFiles() {}
    @JvmStatic fun shareFiles(files: Array<String>) {}
}