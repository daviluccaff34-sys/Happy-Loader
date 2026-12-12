package com.happyloader.host

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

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
            setPadding(0, dp(10), 0, dp(28))
        }
        root.addView(subtitle, LinearLayout.LayoutParams(-1, -2))

        val status = TextView(this).apply {
            text = "Aplicativo instalado"
            textSize = 16f
            setTextColor(0xFF79D7A5.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(24))
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2))

        val modsButton = Button(this).apply {
            text = "Mods"
            isAllCaps = false
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Mods")
                    .setMessage("O gerenciador visual de mods ainda está em desenvolvimento. O suporte de integração com Geometry Dash também não está concluído.")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
        root.addView(modsButton, LinearLayout.LayoutParams(-1, -2))

        val settingsButton = Button(this).apply {
            text = "Configurações"
            isAllCaps = false
            setOnClickListener { showSettings() }
        }
        val settingsParams = LinearLayout.LayoutParams(-1, -2)
        settingsParams.topMargin = dp(8)
        root.addView(settingsButton, settingsParams)

        val footer = TextView(this).apply {
            text = "Happy Loader 0.1.1 • Android ARM64"
            textSize = 12f
            setTextColor(0xFF7E899F.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(32), 0, 0)
        }
        root.addView(footer, LinearLayout.LayoutParams(-1, -2))

        setContentView(root)
    }

    private fun showSettings() {
        AlertDialog.Builder(this)
            .setTitle("Configurações")
            .setMessage(
                "Package: com.davilucca.happyloader\n" +
                "Versões-alvo: Geometry Dash 2.209 / 2.2091\n" +
                "Arquitetura: ARM64 (arm64-v8a)\n" +
                "Armazenamento dos mods: privado do aplicativo"
            )
            .setPositiveButton("Fechar", null)
            .show()
    }
}
