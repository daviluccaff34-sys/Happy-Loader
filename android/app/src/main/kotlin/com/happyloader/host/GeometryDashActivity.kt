package com.happyloader.host

import android.app.Activity
import android.content.pm.PackageInfo
import android.os.Build
import android.os.Bundle
import android.widget.Toast

/**
 * Safe hand-off to the Play Store installation.
 *
 * The experimental in-process Cocos/JNI host is intentionally not used here:
 * a companion app cannot assume access to another app's native runtime/JNI
 * surface. That experimental path could terminate the process on-device.
 * This activity opens the official game's own launcher and does not claim
 * that mods are injected.
 */
class GeometryDashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val info: PackageInfo = packageManager.getPackageInfo(GeometryDashTarget.PACKAGE_NAME, 0)
            val versionCode = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            require(versionCode in GeometryDashTarget.SUPPORTED_ANDROID_VERSION_CODES) {
                "Geometry Dash incompatível: ${info.versionName} ($versionCode). " +
                    "Códigos aceitos: ${GeometryDashTarget.SUPPORTED_ANDROID_VERSION_CODES.sorted().joinToString(", ")}."
            }

            val launchIntent = packageManager.getLaunchIntentForPackage(GeometryDashTarget.PACKAGE_NAME)
                ?: error("O Android não encontrou a tela inicial do Geometry Dash.")
            Toast.makeText(
                this,
                "Abrindo Geometry Dash. A integração nativa de mods está desativada nesta versão para evitar crash.",
                Toast.LENGTH_LONG
            ).show()
            launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent)
        } catch (error: Throwable) {
            android.util.Log.e("HappyLoader", "Falha ao abrir Geometry Dash", error)
            Toast.makeText(this, error.message ?: "Não foi possível abrir Geometry Dash.", Toast.LENGTH_LONG).show()
        } finally {
            finish()
        }
    }
}
