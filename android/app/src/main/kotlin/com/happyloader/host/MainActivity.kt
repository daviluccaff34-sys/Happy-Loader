package com.happyloader.host

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipFile

class MainActivity : Activity() {
    private lateinit var list: LinearLayout
    private lateinit var status: TextView
    private lateinit var packageDirectory: File
    private var host: HappyHost? = null
    private val installed = linkedMapOf<String, ModEntry>()
    private val enabled = mutableSetOf<String>()

    private data class ModEntry(
        val id: String,
        val name: String,
        val version: String,
        val author: String,
        val file: File
    )

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        packageDirectory = File(filesDir, "happy-packages")
        if (!packageDirectory.exists()) packageDirectory.mkdirs()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(18))
            setBackgroundColor(0xFF10131C.toInt())
        }

        val title = TextView(this).apply {
            text = "HAPPY LOADER"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }
        root.addView(title, LinearLayout.LayoutParams(-1, -2))

        val subtitle = TextView(this).apply {
            text = "Gerenciador de mods .happy • Geometry Dash 2.2091"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(0xFFB8C2D8.toInt())
            setPadding(0, dp(8), 0, dp(14))
        }
        root.addView(subtitle, LinearLayout.LayoutParams(-1, -2))

        status = TextView(this).apply {
            text = "Iniciando Happy Core..."
            textSize = 13f
            setTextColor(0xFF9BAAC4.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(12))
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2))

        val importButton = Button(this).apply {
            text = "＋  Importar arquivo .happy"
            isAllCaps = false
            setOnClickListener { choosePackage() }
        }
        root.addView(importButton, LinearLayout.LayoutParams(-1, -2))

        val refreshButton = Button(this).apply {
            text = "Atualizar lista"
            isAllCaps = false
            setOnClickListener { renderMods() }
        }
        root.addView(refreshButton, LinearLayout.LayoutParams(-1, -2))

        val launchButton = Button(this).apply {
            text = "▶  Iniciar Geometry Dash com Happy"
            isAllCaps = false
            setOnClickListener {
                getSharedPreferences("happy", MODE_PRIVATE)
                    .edit().putStringSet("enabled_mods", enabled.toSet()).apply()
                try {
                    startActivity(Intent(this@MainActivity, GeometryDashActivity::class.java))
                } catch (error: Throwable) {
                    status.text = "Não foi possível abrir o jogo: ${error.message}"
                    status.setTextColor(0xFFFF8A80.toInt())
                }
            }
        }
        root.addView(launchButton, LinearLayout.LayoutParams(-1, -2))

        val section = TextView(this).apply {
            text = "SEUS MODS"
            textSize = 12f
            setTextColor(0xFF8FA3C7.toInt())
            setPadding(0, dp(18), 0, dp(8))
        }
        root.addView(section, LinearLayout.LayoutParams(-1, -2))

        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "Happy Loader • formato .happy v1 • Android ARM64"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(0xFF71809A.toInt())
            setPadding(0, dp(12), 0, 0)
        }
        root.addView(footer, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)

        try {
            enabled.addAll(getSharedPreferences("happy", MODE_PRIVATE)
                .getStringSet("enabled_mods", mutableSetOf()) ?: emptySet())
            host = HappyHost(this, GeometryDashTarget.GAME_VERSION)
            loadSavedPackages()
            status.text = "Happy Core pronto • ${installed.size} mod(s) importado(s)"
            status.setTextColor(0xFF79D7A5.toInt())
        } catch (error: Throwable) {
            status.text = "Erro ao iniciar Happy Core: ${error.message}"
            status.setTextColor(0xFFFF8A80.toInt())
        }
        renderMods()
    }

    private fun choosePackage() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                "application/zip",
                "application/octet-stream",
                "application/x-zip-compressed"
            ))
        }
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_PACKAGE)
    }

    @Deprecated("Using the platform document picker for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PACKAGE || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        importPackage(uri)
    }

    private fun importPackage(uri: Uri) {
        try {
            val temp = File(cacheDir, "incoming-${System.currentTimeMillis()}.happy")
            contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Não foi possível abrir o arquivo escolhido." }
                temp.outputStream().use { output -> input.copyTo(output) }
            }

            val entry = readManifest(temp)
            require(!installed.containsKey(entry.id)) {
                "Já existe um mod com o ID ${entry.id}."
            }

            val destination = File(packageDirectory, "${entry.id}.happy")
            if (!temp.renameTo(destination)) {
                temp.copyTo(destination, overwrite = true)
                temp.delete()
            }
            val saved = entry.copy(file = destination)

            // The native Core checks the complete package manifest and game version.
            host?.loadPackage(destination)
                ?: error("Happy Core não está inicializado.")
            installed[saved.id] = saved
            status.text = "Importado: ${saved.name} ${saved.version}"
            getSharedPreferences("happy", MODE_PRIVATE)
                .edit().putStringSet("enabled_mods", enabled.toSet()).apply()
            status.setTextColor(0xFF79D7A5.toInt())
            renderMods()
        } catch (error: Throwable) {
            status.text = "Falha ao importar: ${error.message ?: "arquivo inválido"}"
            status.setTextColor(0xFFFF8A80.toInt())
        }
    }

    private fun readManifest(file: File): ModEntry {
        ZipFile(file).use { zip ->
            val manifestEntry = zip.getEntry("manifest.json")
                ?: error("O .happy não possui manifest.json na raiz.")
            require(!manifestEntry.isDirectory && manifestEntry.size <= 1024 * 1024) {
                "manifest.json inválido ou maior que 1 MiB."
            }
            val jsonText = zip.getInputStream(manifestEntry).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val json = JSONObject(jsonText)
            val id = json.getString("id")
            require(Regex("^[a-z0-9._-]+$").matches(id)) { "ID de mod inválido." }
            return ModEntry(
                id = id,
                name = json.getString("name"),
                version = json.getString("version"),
                author = json.optString("author", "Desconhecido"),
                file = file
            )
        }
    }

    private fun loadSavedPackages() {
        packageDirectory.listFiles { file -> file.isFile && file.extension == "happy" }
            ?.sortedBy { it.name }
            ?.forEach { file ->
                try {
                    val entry = readManifest(file)
                    if (installed.containsKey(entry.id)) return@forEach
                    host?.loadPackage(file)
                    installed[entry.id] = entry
                } catch (_: Throwable) {
                    // Keep invalid packages on disk for the user to inspect or remove.
                }
            }
        enabled.toList().forEach { id ->
            if (installed.containsKey(id)) runCatching { host?.enableMod(id) }
        }
    }

    private fun toggleMod(entry: ModEntry) {
        try {
            val loader = host ?: error("Happy Core não está inicializado.")
            if (enabled.contains(entry.id)) {
                loader.disableMod(entry.id)
                enabled.remove(entry.id)
                status.text = "${entry.name} desativado."
            } else {
                loader.enableMod(entry.id)
                enabled.add(entry.id)
                status.text = "${entry.name} ativado."
            }
            status.setTextColor(0xFF79D7A5.toInt())
            renderMods()
        } catch (error: Throwable) {
            status.text = "Erro em ${entry.name}: ${error.message}"
            status.setTextColor(0xFFFF8A80.toInt())
        }
    }

    private fun removeMod(entry: ModEntry) {
        AlertDialog.Builder(this)
            .setTitle("Remover ${entry.name}?")
            .setMessage("O arquivo .happy será removido do armazenamento privado do Happy Loader.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Remover") { _, _ ->
                try {
                    if (enabled.contains(entry.id)) {
                        host?.disableMod(entry.id)
                        enabled.remove(entry.id)
                    }
                    // A loaded package cannot be unregistered in this Core version.
                    // Remove it from disk and it will disappear after restarting the app.
                    entry.file.delete()
                    installed.remove(entry.id)
                    status.text = "Arquivo removido. Reinicie o Happy Loader para limpar o registro nativo."
                    renderMods()
                } catch (error: Throwable) {
                    status.text = "Não foi possível remover: ${error.message}"
                }
            }
            .show()
    }

    private fun renderMods() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        if (installed.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Nenhum mod importado.\nToque em “Importar arquivo .happy” para começar."
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(0xFF9BAAC4.toInt())
                setPadding(dp(12), dp(28), dp(12), dp(28))
            }
            list.addView(empty)
            return
        }

        installed.values.forEach { entry ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                setBackgroundColor(0xFF1B2231.toInt())
            }
            val name = TextView(this).apply {
                text = entry.name
                textSize = 17f
                setTextColor(0xFFFFFFFF.toInt())
            }
            card.addView(name)
            val details = TextView(this).apply {
                text = "${entry.id}  •  v${entry.version}\nAutor: ${entry.author}\n" +
                    if (enabled.contains(entry.id)) "Estado: ATIVO" else "Estado: DESATIVADO"
                textSize = 12f
                setTextColor(if (enabled.contains(entry.id)) 0xFF79D7A5.toInt() else 0xFFB8C2D8.toInt())
                setPadding(0, dp(5), 0, dp(8))
            }
            card.addView(details)
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val toggle = Button(this).apply {
                text = if (enabled.contains(entry.id)) "Desativar" else "Ativar"
                isAllCaps = false
                setOnClickListener { toggleMod(entry) }
            }
            actions.addView(toggle, LinearLayout.LayoutParams(0, -2, 1f))
            val remove = Button(this).apply {
                text = "Remover"
                isAllCaps = false
                setOnClickListener { removeMod(entry) }
            }
            val removeParams = LinearLayout.LayoutParams(0, -2, 1f)
            removeParams.leftMargin = dp(6)
            actions.addView(remove, removeParams)
            card.addView(actions)
            val cardParams = LinearLayout.LayoutParams(-1, -2)
            cardParams.bottomMargin = dp(10)
            list.addView(card, cardParams)
        }
    }

    override fun onDestroy() {
        host?.close()
        host = null
        super.onDestroy()
    }

    companion object {
        private const val REQUEST_PACKAGE = 5201
    }
}
