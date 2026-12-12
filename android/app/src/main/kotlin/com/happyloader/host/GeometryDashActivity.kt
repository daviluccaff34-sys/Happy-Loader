package com.happyloader.host

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.io.File

/**
 * Happy Loader's game-session Activity.
 *
 * This is the Android-side owner of the Happy runtime, following the
 * game-Activity lifecycle pattern: create the native host when the Activity
 * starts, keep it for the session, and release it when the Activity ends.
 *
 * The Play Store build of Geometry Dash does not expose its Cocos2d game
 * Activity or renderer as an embeddable Android component. Therefore this
 * Activity does not pretend to render the game yet. A game-side Cocos2d
 * adapter must be connected before the actual game can be hosted here.
 */
class GeometryDashActivity : Activity() {
    private var happyHost: HappyHost? = null
    private lateinit var statusView: TextView
    private lateinit var modsDirectory: File

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
            setBackgroundColor(0xFF10131C.toInt())
        }

        val title = TextView(this).apply {
            text = "HAPPY LOADER"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }
        root.addView(title)

        val target = TextView(this).apply {
            text = "Geometry Dash 2.2091  •  Android 2.2.145 (42)\nARM64"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFFB8C2D8.toInt())
            setPadding(0, dp(12), 0, dp(20))
        }
        root.addView(target)

        statusView = TextView(this).apply {
            text = "Inicializando runtime nativo..."
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFFB8C2D8.toInt())
            setPadding(0, 0, 0, dp(16))
        }
        root.addView(statusView)

        val modsButton = Button(this).apply {
            text = "Abrir pasta de mods .happy"
            isAllCaps = false
            setOnClickListener {
                statusView.text = "Pasta privada dos mods:\n${modsDirectory.absolutePath}"
            }
        }
        root.addView(modsButton, LinearLayout.LayoutParams(-1, -2))

        val closeButton = Button(this).apply {
            text = "Voltar"
            isAllCaps = false
            setOnClickListener { finish() }
        }
        val closeParams = LinearLayout.LayoutParams(-1, -2)
        closeParams.topMargin = dp(8)
        root.addView(closeButton, closeParams)

        setContentView(root)

        try {
            modsDirectory = File(filesDir, "happy-mods")
            if (!modsDirectory.exists() && !modsDirectory.mkdirs()) {
                error("Não foi possível criar a pasta privada de mods.")
            }
            happyHost = HappyHost(this, GeometryDashTarget.GAME_VERSION)
            statusView.text =
                "Runtime Happy inicializado.\n" +
                "Mods .happy: ${modsDirectory.absolutePath}\n\n" +
                "A conexão com o renderer Cocos2d do jogo ainda precisa ser implementada."
        } catch (error: Throwable) {
            statusView.text = "Falha ao iniciar Happy Runtime:\n${error.message}"
        }
    }

    override fun onPause() {
        super.onPause()
        // The native host remains alive while this Activity is paused,
        // matching a game session that may temporarily lose foreground focus.
    }

    override fun onDestroy() {
        happyHost?.close()
        happyHost = null
        super.onDestroy()
    }
}
