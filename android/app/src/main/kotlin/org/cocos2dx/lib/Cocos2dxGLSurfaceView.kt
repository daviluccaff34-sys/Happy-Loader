package org.cocos2dx.lib

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.KeyEvent
import android.view.MotionEvent

/** Touch and lifecycle bridge for the Geometry Dash Cocos2d renderer. */
class Cocos2dxGLSurfaceView(context: Context) : GLSurfaceView(context) {
    lateinit var cocosRenderer: Cocos2dxRenderer
    init {
        setEGLContextClientVersion(2)
        preserveEGLContextOnPause = true
        isFocusableInTouchMode = true
    }
    fun attachRenderer(renderer: Cocos2dxRenderer) {
        cocosRenderer = renderer
        setRenderer(renderer)
    }
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (::cocosRenderer.isInitialized) cocosRenderer.setScreenWidthAndHeight(w, h)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val count = event.pointerCount
        val ids = IntArray(count) { event.getPointerId(it) }
        val xs = FloatArray(count) { event.getX(it) }
        val ys = FloatArray(count) { event.getY(it) }
        val timestamp = event.eventTime / 1000.0
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = event.actionIndex
                queueEvent { cocosRenderer.touchDown(ids[i], xs[i], ys[i], timestamp) }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val i = event.actionIndex
                queueEvent { cocosRenderer.touchUp(ids[i], xs[i], ys[i], timestamp) }
            }
            MotionEvent.ACTION_MOVE -> queueEvent { cocosRenderer.touchMove(ids, xs, ys, timestamp) }
            MotionEvent.ACTION_CANCEL -> queueEvent { cocosRenderer.touchCancel(ids, xs, ys, timestamp) }
        }
        return true
    }
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_MENU) {
            queueEvent { cocosRenderer.keyDown(keyCode) }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
    companion object {
        @JvmStatic fun openIMEKeyboard() {}
        @JvmStatic fun closeIMEKeyboard() {}
    }
}