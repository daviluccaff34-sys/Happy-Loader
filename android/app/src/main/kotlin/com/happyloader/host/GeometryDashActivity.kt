package com.happyloader.host

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.pm.PackageManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity

/**
 * Happy Loader's Geometry Dash session entry point.
 *
 * Android does not allow this Activity to embed the Play Store game's private
 * Activity/process. It prepares the Happy session and launches the official
 * game through its public launch intent. In-process mod execution still needs
 * a supported integration point in the game process.
 */
class GeometryDashActivity : Activity() {
    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    @Suppress("DEPRECATION")
    private fun installedGameMatches(): Boolean {
        return try {
            val info = if (android.os.Build.VERSION.SDK_INT >= 33) {
                packageManager.getPackageInfo(
                    GeometryDashTarget.PACKAGE_NAME,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                packageManager.getPackageInfo(GeometryDashTarget.PACKAGE_NAME, 0)
            }
            val code = if (android.os.Build.VERSION.SDK_INT >= 28) {
                info.longVersionCode
            } else {
                info.versionCode.toLong()
            }
            info.versionName == GeometryDashTarget.ANDROID_VERSION_NAME &&
                code == GeometryDashTarget.ANDROID_VERSION_CODE
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(28), dp(24), dp(28))
            setBackgroundColor(0xFF10131C.toInt())
        }

        val title = TextView(this).apply {
            text = "GEOMETRY DASH SESSION"
            textSize = 22f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(title)

        val details = TextView(this).apply {
            text = "Game version: ${GeometryDashTarget.GAME_VERSION}\n" +
                "Android version name: ${GeometryDashTarget.ANDROID_VERSION_NAME}\n" +
                "Android version code: ${GeometryDashTarget.ANDROID_VERSION_CODE}\n" +
                "Package: ${GeometryDashTarget.PACKAGE_NAME}"
            textSize = 14f
            setTextColor(0xFFB8C2D8.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(22))
        }
        root.addView(details)

        val launch = Button(this).apply {
            text = "Iniciar Geometry Dash"
            isAllCaps = false
            setOnClickListener {
                val intent = packageManager.getLaunchIntentForPackage(
                    GeometryDashTarget.PACKAGE_NAME
                )
                if (intent == null) {
                    AlertDialog.Builder(this@GeometryDashActivity)
                        .setMessage("Geometry Dash não está instalado.")
                        .setPositiveButton("OK", null)
                        .show()
                } else {
                    startActivity(intent)
                }
            }
        }
        root.addView(launch, LinearLayout.LayoutParams(-1, -2))

        val status = TextView(this).apply {
            text = if (installedGameMatches()) {
                "Versão Android identificada: compatível com os valores configurados."
            } else {
                "A versão instalada não corresponde a 2.2.145 (code 42), ou o jogo não foi encontrado."
            }
            textSize = 13f
            setTextColor(0xFFB8C2D8.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, 0)
        }
        root.addView(status)

        setContentView(root)
    }
}
