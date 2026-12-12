package org.fmod

import android.content.Context
import android.content.res.AssetManager

/**
 * Small FMOD Android callback surface expected by the game's native library.
 * FMOD's actual audio engine remains the game's bundled libfmod.so.
 */
object FMOD {
    private var context: Context? = null
    @JvmStatic fun init(value: Context?) { context = value }
    @JvmStatic fun close() { context = null }
    @JvmStatic fun checkInit(): Boolean = context != null
    @JvmStatic fun getAssetManager(): AssetManager? = context?.assets
    @JvmStatic fun supportsLowLatency(): Boolean =
        context?.packageManager?.hasSystemFeature("android.hardware.audio.low_latency") == true
    @JvmStatic fun supportsAAudio(): Boolean = android.os.Build.VERSION.SDK_INT >= 27
    @JvmStatic fun lowLatencyFlag(): Boolean = supportsLowLatency()
    @JvmStatic fun proAudioFlag(): Boolean =
        context?.packageManager?.hasSystemFeature("android.hardware.audio.pro") == true
    @JvmStatic fun getOutputSampleRate(): Int = 48000
    @JvmStatic fun getOutputBlockSize(): Int = 256
    @JvmStatic fun isBluetoothOn(): Boolean = false
    @JvmStatic fun getAudioDevices(type: Int): Array<android.media.AudioDeviceInfo> =
        (context?.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager)
            ?.getDevices(type) ?: emptyArray()
    @JvmStatic fun fileDescriptorFromUri(uri: String?): Int = -1
    @JvmStatic external fun OutputAAudioHeadphonesChanged()
    @JvmStatic external fun SetInputEnumerationChanged()
    @JvmStatic external fun SetOutputEnumerationChanged()
}