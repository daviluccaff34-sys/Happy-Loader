package org.cocos2dx.lib

import android.opengl.GLSurfaceView
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/** JNI-compatible renderer entry points used by the Android Geometry Dash build. */
class Cocos2dxRenderer : GLSurfaceView.Renderer {
    companion object {
        @JvmStatic fun setAnimationInterval(interval: Double) {}
        @JvmStatic private external fun nativeInit(width: Int, height: Int)
        @JvmStatic private external fun nativeRender()
        @JvmStatic private external fun nativeOnPause()
        @JvmStatic private external fun nativeOnResume()
        @JvmStatic private external fun nativeKeyboardWillShow(offset: Int)
        @JvmStatic private external fun nativeKeyboardEvent(keyCode: Int, down: Boolean, repeat: Boolean, timestamp: Double, shift: Boolean, ctrl: Boolean, alt: Boolean)
        @JvmStatic private external fun nativeScroll(x: Float, y: Float, scrollY: Float, scrollX: Float)
        @JvmStatic private external fun nativeTouchesBegin(id: Int, x: Float, y: Float, timestamp: Double)
        @JvmStatic private external fun nativeTouchesEnd(id: Int, x: Float, y: Float, timestamp: Double)
        @JvmStatic private external fun nativeTouchesMove(ids: IntArray, xs: FloatArray, ys: FloatArray, timestamp: Double)
        @JvmStatic private external fun nativeTouchesCancel(ids: IntArray, xs: FloatArray, ys: FloatArray, timestamp: Double)
        @JvmStatic private external fun nativeKeyDown(keyCode: Int): Boolean
        @JvmStatic private external fun nativeGetContentText(): String
        @JvmStatic private external fun nativeInsertText(text: String)
        @JvmStatic private external fun nativeDeleteBackward()
        @JvmStatic private external fun nativeTextClosed()
    }
    @Volatile private var width = 0
    @Volatile private var height = 0
    @Volatile private var initialized = false
    fun setScreenWidthAndHeight(w: Int, h: Int) { width = w; height = h }
    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) { initialized = false }
    override fun onSurfaceChanged(gl: GL10?, w: Int, h: Int) {
        width = w
        height = h
        if (!initialized && w > 0 && h > 0) {
            nativeInit(w, h)
            initialized = true
        }
    }
    override fun onDrawFrame(gl: GL10?) = nativeRender()
    fun pause() = nativeOnPause()
    fun resume() = nativeOnResume()
    fun keyboardWillShow(offset: Int) = nativeKeyboardWillShow(offset)
    fun keyboardEvent(keyCode: Int, down: Boolean, repeat: Boolean, timestamp: Double, shift: Boolean, ctrl: Boolean, alt: Boolean) =
        nativeKeyboardEvent(keyCode, down, repeat, timestamp, shift, ctrl, alt)
    fun scroll(x: Float, y: Float, scrollY: Float, scrollX: Float) = nativeScroll(x, y, scrollY, scrollX)
    fun touchDown(id: Int, x: Float, y: Float, t: Double) = nativeTouchesBegin(id, x, y, t)
    fun touchUp(id: Int, x: Float, y: Float, t: Double) = nativeTouchesEnd(id, x, y, t)
    fun touchMove(ids: IntArray, xs: FloatArray, ys: FloatArray, t: Double) = nativeTouchesMove(ids, xs, ys, t)
    fun touchCancel(ids: IntArray, xs: FloatArray, ys: FloatArray, t: Double) = nativeTouchesCancel(ids, xs, ys, t)
    fun keyDown(code: Int) = nativeKeyDown(code)
    fun contentText(): String = nativeGetContentText()
    fun insertText(value: String) = nativeInsertText(value)
    fun deleteBackward() = nativeDeleteBackward()
    fun textClosed() = nativeTextClosed()
}