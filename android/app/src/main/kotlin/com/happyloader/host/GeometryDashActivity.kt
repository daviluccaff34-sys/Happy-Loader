package com.happyloader.host

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.pm.PackageInfo
import android.content.res.AssetManager
import android.os.Bundle
import android.os.Environment
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import android.opengl.GLSurfaceView
import org.cocos2dx.lib.Cocos2dxGLSurfaceView
import org.cocos2dx.lib.Cocos2dxHelper
import org.cocos2dx.lib.Cocos2dxRenderer
import org.fmod.FMOD
import com.customRobTop.BaseRobTopActivity
import com.customRobTop.JniToCpp
import java.io.File
import java.util.zip.ZipFile

/** Happy-owned Activity hosting the installed Geometry Dash Cocos renderer. */
class GeometryDashActivity : Activity() {
    private var glView: Cocos2dxGLSurfaceView? = null
    private var renderer: Cocos2dxRenderer? = null
    private var happyHost: HappyHost? = null
    private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        try {
            FMOD.init(this)
            val gameInfo = packageManager.getPackageInfo(GeometryDashTarget.PACKAGE_NAME, 0)
            verifyTarget(gameInfo)
            attachGameAssets(gameInfo)
            Cocos2dxHelper.init(this, this)
            runCatching { System.loadLibrary("c++_shared") }
            loadGameLibrary(gameInfo, "c++_shared", optional = true)
            loadGameLibrary(gameInfo, "fmod")
            loadGameLibrary(gameInfo, "cocos2dcpp")
            Cocos2dxHelper.nativeSetApkPath(gameInfo.applicationInfo!!.sourceDir)
            JniToCpp.setupHSSAssets(gameInfo.applicationInfo!!.sourceDir, Environment.getExternalStorageDirectory().absolutePath)
            BaseRobTopActivity.setCurrentActivity(this)
            startHappyRuntime()
            createGameSurface()
        } catch (error: Throwable) {
            showFatal("Não foi possível iniciar Geometry Dash", error)
        }
    }

    private fun verifyTarget(info: PackageInfo) {
        val versionCode = if (android.os.Build.VERSION.SDK_INT >= 28) info.longVersionCode else {
            @Suppress("DEPRECATION") info.versionCode.toLong()
        }
        require(versionCode in GeometryDashTarget.SUPPORTED_ANDROID_VERSION_CODES) {
            "Versão Android incompatível. Códigos aceitos: ${GeometryDashTarget.SUPPORTED_ANDROID_VERSION_CODES.sorted().joinToString(", ")}. Encontrado ${info.versionName} ($versionCode)."
        }
    }

    private fun attachGameAssets(info: PackageInfo) {
        val method = AssetManager::class.java.getDeclaredMethod("addAssetPath", String::class.java)
        method.isAccessible = true
        method.invoke(assets, info.applicationInfo!!.sourceDir)
        info.applicationInfo?.splitSourceDirs?.forEach { method.invoke(assets, it) }
    }

    private fun loadGameLibrary(info: PackageInfo, name: String, optional: Boolean = false) {
        val fileName = "lib$name.so"
        val appInfo = info.applicationInfo!!
        val extracted = File(appInfo.nativeLibraryDir, fileName)
        try {
            if (extracted.isFile) {
                System.load(extracted.absolutePath)
                return
            }
            val copied = File(cacheDir, "gd-libs/$fileName")
            copied.parentFile?.mkdirs()
            var copiedFromApk = false
            val apkFiles = buildList {
                add(appInfo.sourceDir)
                appInfo.splitSourceDirs?.let { addAll(it) }
            }
            for (apk in apkFiles) {
                try {
                    ZipFile(apk).use { zip ->
                        val entry = zip.getEntry("lib/arm64-v8a/$fileName") ?: return@use
                        zip.getInputStream(entry).use { input -> copied.outputStream().use { output -> input.copyTo(output) } }
                        copiedFromApk = true
                    }
                } catch (_: Exception) { }
                if (copiedFromApk) break
            }
            if (copiedFromApk) {
                System.load(copied.absolutePath)
                return
            }
            if (!optional) error("$fileName não foi encontrado na instalação do Geometry Dash.")
        } catch (error: UnsatisfiedLinkError) {
            if (optional) return
            throw IllegalStateException("Falha ao carregar $fileName: ${error.message}", error)
        }
    }

    private fun startHappyRuntime() {
        happyHost = HappyHost(this, GeometryDashTarget.GAME_VERSION)
        val packageDir = File(filesDir, "happy-packages")
        packageDir.listFiles { file -> file.isFile && file.extension == "happy" }
            ?.sortedBy { it.name }
            ?.forEach { packageFile ->
                happyHost?.loadPackage(packageFile)
                val id = runCatching {
                    ZipFile(packageFile).use { zip ->
                        val entry = zip.getEntry("manifest.json") ?: return@use null
                        org.json.JSONObject(zip.getInputStream(entry).bufferedReader().use { it.readText() }).optString("id")
                    }
                }.getOrNull()
                if (!id.isNullOrBlank() && getSharedPreferences("happy", MODE_PRIVATE)
                        .getStringSet("enabled_mods", mutableSetOf())?.contains(id) == true) {
                    happyHost?.enableMod(id)
                }
            }
    }

    private fun createGameSurface() {
        val frame = FrameLayout(this)
        val view = Cocos2dxGLSurfaceView(this)
        view.setEGLConfigChooser(8, 8, 8, 8, 16, 8)
        val gameRenderer = Cocos2dxRenderer()
        view.attachRenderer(gameRenderer)
        view.renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        frame.addView(view, FrameLayout.LayoutParams(-1, -1))
        glView = view
        renderer = gameRenderer
        setContentView(frame)
    }

    private fun showFatal(title: String, error: Throwable) {
        val text = TextView(this).apply {
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 15f
            setPadding(36, 36, 36, 36)
            text = "$title\n\n${error.message ?: error.javaClass.simpleName}\n\nVeja os detalhes no logcat: HappyLoader"
        }
        setContentView(FrameLayout(this).apply {
            setBackgroundColor(0xFF171923.toInt())
            addView(text)
        })
        android.util.Log.e("HappyLoader", title, error)
    }

    override fun onResume() {
        super.onResume()
        if (running) return
        glView?.onResume()
        renderer?.let { r -> glView?.queueEvent { r.resume() } }
        running = true
    }

    override fun onPause() {
        if (running) {
            renderer?.let { r -> glView?.queueEvent { r.pause() } }
            glView?.onPause()
            running = false
        }
        super.onPause()
    }

    override fun onBackPressed() {
        glView?.queueEvent { renderer?.keyDown(KeyEvent.KEYCODE_BACK) }
    }

    override fun onDestroy() {
        happyHost?.close()
        happyHost = null
        Cocos2dxHelper.clear()
        FMOD.close()
        super.onDestroy()
    }
}