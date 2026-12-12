package com.happyloader.host

import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val gamePackage = "com.robtopx.geometryjump"
    private lateinit var gameStatus: TextView
    private lateinit var gameDetails: TextView
    private lateinit var openGameButton: Button

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    @Suppress("DEPRECATION")
    private fun getGamePackageInfo(): PackageInfo? {
        return try {
            if (Build.VERSION.SDK_INT >= 33) {
                packageManager.getPackageInfo(
                    gamePackage,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                packageManager.getPackageInfo(gamePackage, 0)
            }
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }

    private fun refreshGameDetection() {
        val info = getGamePackageInfo()
        if (info == null) {
            gameStatus.text = "Geometry Dash não encontrado"
            gameStatus.setTextColor(0xFFFF8A80.toInt())
            gameDetails.text =
                "Pacote procurado: $gamePackage\n" +
                "Instale/atualize o jogo pela Play Store e toque em Verificar novamente."
            openGameButton.isEnabled = false
            return
        }

        val version = info.versionName ?: "desconhecida"
        val versionCode = if (Build.VERSION.SDK_INT >= 28) {
            info.longVersionCode.toString()
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toString()
        }
        val appInfo = info.applicationInfo
        val gameAbis = if (Build.VERSION.SDK_INT >= 23) {
            Build.SUPPORTED_ABIS.joinToString(", ")
        } else {
            "ABI não disponível"
        }
        val nativeDir = appInfo?.nativeLibraryDir ?: "indisponível"
        val supportsArm64 = Build.SUPPORTED_ABIS.contains("arm64-v8a")

        gameStatus.text = "Geometry Dash encontrado!"
        gameStatus.setTextColor(0xFF79D7A5.toInt())
        gameDetails.text =
            "Versão instalada: $version\n" +
            "Version code: $versionCode\n" +
            "Pacote: $gamePackage\n" +
            "ABIs deste celular: $gameAbis\n" +
            "Bibliotecas do jogo: $nativeDir\n" +
            "Compatibilidade ARM64: " +
            if (supportsArm64) "dispositivo compatível" else "não disponível"

        openGameButton.isEnabled = packageManager.getLaunchIntentForPackage(gamePackage) != null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(36), dp(24), dp(24))
            setBackgroundColor(0xFF10131C.toInt())
        }

        val title = TextView(this).apply {
            text = "HAPPY LOADER"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(-1, -2))

        val subtitle = TextView(this).apply {
            text = "Mod loader independente para Geometry Dash"
            textSize = 14f
            setTextColor(0xFFB8C2D8.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(22))
        }
        root.addView(subtitle, LinearLayout.LayoutParams(-1, -2))

        gameStatus = TextView(this).apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
        }
        root.addView(gameStatus, LinearLayout.LayoutParams(-1, -2))

        gameDetails = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFB8C2D8.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(4), dp(8), dp(18))
        }
        root.addView(gameDetails, LinearLayout.LayoutParams(-1, -2))

        val verifyButton = Button(this).apply {
            text = "Verificar novamente"
            isAllCaps = false
            setOnClickListener { refreshGameDetection() }
        }
        root.addView(verifyButton, LinearLayout.LayoutParams(-1, -2))

        openGameButton = Button(this).apply {
            text = "Abrir Geometry Dash"
            isAllCaps = false
            isEnabled = false
            setOnClickListener {
                startActivity(android.content.Intent(this, GeometryDashActivity::class.java))
            }
        }
        val openParams = LinearLayout.LayoutParams(-1, -2)
        openParams.topMargin = dp(8)
        root.addView(openGameButton, openParams)

        val modsButton = Button(this).apply {
            text = "Mods"
            isAllCaps = false
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Gerenciador de mods")
                    .setMessage(
                        "O formato .happy, o SDK e o núcleo nativo estão em desenvolvimento. " +
                        "A detecção do jogo não significa que os mods já estejam sendo executados dentro dele."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
        val modsParams = LinearLayout.LayoutParams(-1, -2)
        modsParams.topMargin = dp(8)
        root.addView(modsButton, modsParams)

        val settingsButton = Button(this).apply {
            text = "Configurações"
            isAllCaps = false
            setOnClickListener { showSettings() }
        }
        val settingsParams = LinearLayout.LayoutParams(-1, -2)
        settingsParams.topMargin = dp(8)
        root.addView(settingsButton, settingsParams)

        val footer = TextView(this).apply {
            text = "Happy Loader 0.1.2 • Android ARM64"
            textSize = 12f
            setTextColor(0xFF7E899F.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, 0)
        }
        root.addView(footer, LinearLayout.LayoutParams(-1, -2))

        setContentView(root)
        refreshGameDetection()
    }

    private fun showSettings() {
        AlertDialog.Builder(this)
            .setTitle("Configurações")
            .setMessage(
                "Package: com.davilucca.happyloader\n" +
                "Jogo-alvo: $gamePackage\n" +
                "Versão do jogo: ${GeometryDashTarget.GAME_VERSION}\n" +
                "Version name Android: ${GeometryDashTarget.ANDROID_VERSION_NAME}\n" +
                "Version code Android: ${GeometryDashTarget.ANDROID_VERSION_CODE}\n" +
                "Arquitetura do Happy Loader: arm64-v8a\n" +
                "Armazenamento dos mods: privado do aplicativo"
            )
            .setPositiveButton("Fechar", null)
            .show()
    }
}
