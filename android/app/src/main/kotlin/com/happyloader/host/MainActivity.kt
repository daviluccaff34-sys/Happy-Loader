package com.happyloader.host

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.documentfile.provider.DocumentFile
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipFile

class MainActivity : Activity() {
    companion object {
        private const val REQUEST_PACKAGE = 1001
        private const val REQUEST_MODS_FOLDER = 1002
        private const val PREFS = "happy_geode_bridge"
        private const val PREF_TREE_URI = "geode_mods_tree_uri"
        private val GEODE_PACKAGES = listOf("com.geode.launcher", "com.geode.launcher.play")
        private const val GAME_PACKAGE = "com.robtopx.geometryjump"
    }

    private lateinit var status: TextView
    private lateinit var modsList: LinearLayout
    private lateinit var packageDirectory: File
    private var geodePackage: String? = null
    private var modsTreeUri: Uri? = null
    private val packages = linkedMapOf<String, HappyPackage>()

    private data class HappyPackage(val id: String, val name: String, val version: String, val file: File)

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        packageDirectory = File(filesDir, "happy-packages").apply { mkdirs() }
        geodePackage = findGeodePackage()
        modsTreeUri = getSharedPreferences(PREFS, MODE_PRIVATE).getString(PREF_TREE_URI, null)?.let(Uri::parse)
        buildInterface()
        loadSavedPackages()
        refreshStatus()
        renderPackages()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(18))
            setBackgroundColor(0xFF10131C.toInt())
        }
        root.addView(TextView(this).apply {
            text = "HAPPY LOADER"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }, LinearLayout.LayoutParams(-1, -2))
        root.addView(TextView(this).apply {
            text = "Gerenciador independente • baseado no Geode"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFFB8C2D8.toInt())
            setPadding(0, dp(8), 0, dp(16))
        }, LinearLayout.LayoutParams(-1, -2))
        status = TextView(this).apply {
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(0xFFB8C2D8.toInt())
            setPadding(0, dp(8), 0, dp(12))
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2))
        addButton(root, "Selecionar pasta de mods do Geode") { chooseModsFolder() }
        addButton(root, "Importar mod .happy") { choosePackage() }
        addButton(root, "Atualizar lista") {
            loadSavedPackages()
            refreshStatus()
            renderPackages()
        }
        addButton(root, "Iniciar Geometry Dash com Geode") { launchGeode() }
        root.addView(TextView(this).apply {
            text = "MODS IMPORTADOS"
            textSize = 12f
            setTextColor(0xFF8FA3C7.toInt())
            setPadding(0, dp(18), 0, dp(8))
        }, LinearLayout.LayoutParams(-1, -2))
        val scroll = ScrollView(this)
        modsList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(modsList)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(TextView(this).apply {
            text = "Happy Loader • .happy → Geode .geode"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(0xFF71809A.toInt())
            setPadding(0, dp(12), 0, 0)
        }, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 15f
            minHeight = dp(52)
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    }

    private fun findGeodePackage(): String? = GEODE_PACKAGES.firstOrNull { packageInstalled(it) }

    private fun packageInstalled(packageName: String): Boolean = try {
        if (Build.VERSION.SDK_INT >= 33) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0)
        }
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    private fun refreshStatus() {
        geodePackage = findGeodePackage()
        val geodeText = if (geodePackage == null) "Geode não encontrado. Instale o Geode Launcher primeiro."
            else "Geode detectado • " + geodePackage
        val folderText = if (modsTreeUri == null) "Pasta de mods: não selecionada"
            else "Pasta de mods do Geode conectada"
        status.text = geodeText + "\n" + folderText + "\n" + packages.size + " mod(s) no Happy"
        status.setTextColor(if (geodePackage == null) 0xFFFF8A80.toInt() else 0xFF79D7A5.toInt())
    }

    private fun chooseModsFolder() {
        if (findGeodePackage() == null) {
            status.text = "Instale o Geode Launcher antes de selecionar a pasta."
            status.setTextColor(0xFFFF8A80.toInt())
            return
        }
        @Suppress("DEPRECATION")
        startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), REQUEST_MODS_FOLDER)
    }

    private fun choosePackage() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_PACKAGE)
    }

    @Deprecated("Uses Android document picker for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        when (requestCode) {
            REQUEST_MODS_FOLDER -> saveModsFolder(uri, data.flags)
            REQUEST_PACKAGE -> importHappyPackage(uri)
        }
    }

    private fun saveModsFolder(uri: Uri, flags: Int) {
        val expectedAuthority = findGeodePackage()?.plus(".user")
        if (uri.authority != expectedAuthority) {
            status.text = "Escolha a pasta pelo provedor de arquivos do Geode Launcher."
            status.setTextColor(0xFFFF8A80.toInt())
            return
        }
        val documentId = runCatching { DocumentsContract.getTreeDocumentId(uri) }
            .getOrDefault("").replace('\\', '/')
        if (!documentId.endsWith("game/geode/mods")) {
            status.text = "Selecione exatamente a pasta game/geode/mods do Geode."
            status.setTextColor(0xFFFF8A80.toInt())
            return
        }
        val takeFlags = flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        contentResolver.takePersistableUriPermission(uri, takeFlags)
        modsTreeUri = uri
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(PREF_TREE_URI, uri.toString()).apply()
        packages.values.forEach { runCatching { installIntoGeode(it) } }
        refreshStatus()
        renderPackages()
    }

    private fun importHappyPackage(uri: Uri) {
        try {
            val incoming = File(cacheDir, "incoming-" + System.currentTimeMillis() + ".happy")
            contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Não foi possível abrir o arquivo." }
                incoming.outputStream().use { output -> input.copyTo(output) }
            }
            val metadata = readGeodeManifest(incoming)
            val destination = File(packageDirectory, metadata.first + ".happy")
            incoming.copyTo(destination, overwrite = true)
            incoming.delete()
            val item = HappyPackage(metadata.first, metadata.second, metadata.third, destination)
            packages[item.id] = item
            if (modsTreeUri != null) installIntoGeode(item)
            refreshStatus()
            renderPackages()
            status.text = if (modsTreeUri == null)
                "Mod importado. Selecione a pasta de mods do Geode para instalá-lo."
            else "Mod " + item.name + " instalado no Geode."
            status.setTextColor(0xFF79D7A5.toInt())
        } catch (error: Throwable) {
            status.text = "Falha ao importar .happy: " + (error.message ?: "arquivo inválido")
            status.setTextColor(0xFFFF8A80.toInt())
        }
    }

    private fun readGeodeManifest(file: File): Triple<String, String, String> {
        ZipFile(file).use { zip ->
            val manifest = zip.getEntry("mod.json") ?: error("O .happy precisa conter mod.json na raiz (formato de mod Geode).")
            require(!manifest.isDirectory && manifest.size in 1..(1024L * 1024L)) {
                "mod.json inválido ou maior que 1 MiB."
            }
            val json = JSONObject(zip.getInputStream(manifest).bufferedReader(Charsets.UTF_8).use { it.readText() })
            val id = json.getString("id")
            require(Regex("^[a-zA-Z0-9._-]+$").matches(id)) { "ID de mod inválido." }
            val hasNativeLibrary = zip.entries().asSequence().any {
                !it.isDirectory && it.name.endsWith(".so") && !it.name.startsWith("/") && !it.name.split('/').contains("..")
            }
            require(hasNativeLibrary) { "O pacote não contém uma biblioteca nativa .so." }
            return Triple(id, json.optString("name", id), json.optString("version", "0.0.0"))
        }
    }

    private fun installIntoGeode(item: HappyPackage) {
        val uri = modsTreeUri ?: error("Selecione a pasta de mods do Geode primeiro.")
        val directory = DocumentFile.fromTreeUri(this, uri) ?: error("Não foi possível acessar a pasta de mods do Geode.")
        require(directory.isDirectory) { "O destino escolhido não é uma pasta." }
        val targetName = item.id + ".geode"
        directory.findFile(targetName)?.delete()
        val target = directory.createFile("application/octet-stream", targetName)
            ?: error("O Android não permitiu criar " + targetName + ".")
        contentResolver.openOutputStream(target.uri, "w").use { output ->
            requireNotNull(output) { "Não foi possível gravar o mod no Geode." }
            item.file.inputStream().use { input -> input.copyTo(output) }
        }
    }

    private fun loadSavedPackages() {
        packages.clear()
        packageDirectory.listFiles { file -> file.isFile && file.extension == "happy" }
            ?.sortedBy { it.name }?.forEach { file ->
                runCatching {
                    val meta = readGeodeManifest(file)
                    packages[meta.first] = HappyPackage(meta.first, meta.second, meta.third, file)
                }
            }
    }

    private fun renderPackages() {
        modsList.removeAllViews()
        if (packages.isEmpty()) {
            modsList.addView(TextView(this).apply {
                text = "Nenhum mod importado ainda."
                setTextColor(0xFF9BAAC4.toInt())
                textSize = 14f
                setPadding(0, dp(10), 0, dp(10))
            })
            return
        }
        packages.values.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                setBackgroundColor(0xFF1B2230.toInt())
            }
            card.addView(TextView(this).apply {
                text = item.name
                textSize = 17f
                setTextColor(0xFFFFFFFF.toInt())
            })
            card.addView(TextView(this).apply {
                text = item.id + " • " + item.version
                textSize = 12f
                setTextColor(0xFFB8C2D8.toInt())
            })
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(Button(this@MainActivity).apply {
                text = "Instalar"
                isAllCaps = false
                setOnClickListener {
                    runCatching { installIntoGeode(item) }
                        .onSuccess {
                            status.text = item.name + " enviado ao Geode."
                            status.setTextColor(0xFF79D7A5.toInt())
                        }
                        .onFailure {
                            status.text = "Falha na instalação: " + it.message
                            status.setTextColor(0xFFFF8A80.toInt())
                        }
                }
            }, LinearLayout.LayoutParams(0, -2, 1f))
            actions.addView(Button(this@MainActivity).apply {
                text = "Remover"
                isAllCaps = false
                setOnClickListener {
                    val uri = modsTreeUri
                    if (uri != null) DocumentFile.fromTreeUri(this@MainActivity, uri)?.findFile(item.id + ".geode")?.delete()
                    item.file.delete()
                    packages.remove(item.id)
                    renderPackages()
                    refreshStatus()
                }
            }, LinearLayout.LayoutParams(0, -2, 1f))
            card.addView(actions)
            modsList.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }
    }

    private fun launchGeode() {
        val geode = findGeodePackage()
        if (geode == null) {
            status.text = "Geode Launcher não está instalado."
            status.setTextColor(0xFFFF8A80.toInt())
            return
        }
        if (!packageInstalled(GAME_PACKAGE)) {
            status.text = "Geometry Dash da Play Store não foi encontrado."
            status.setTextColor(0xFFFF8A80.toInt())
            return
        }
        val gameVersionCode = try {
            if (Build.VERSION.SDK_INT >= 28) {
                packageManager.getPackageInfo(GAME_PACKAGE, 0).longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(GAME_PACKAGE, 0).versionCode.toLong()
            }
        } catch (error: Throwable) {
            status.text = "Não foi possível verificar a versão do Geometry Dash: " + error.message
            status.setTextColor(0xFFFF8A80.toInt())
            return
        }
        if (gameVersionCode != 42L && gameVersionCode != 43L) {
            status.text = "Versão do Geometry Dash não suportada pelo Happy: versionCode " + gameVersionCode + ". Aceitas: 42 e 43."
            status.setTextColor(0xFFFF8A80.toInt())
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geode-launcher://main/launch")).setPackage(geode)
            startActivity(intent)
        } catch (error: Throwable) {
            status.text = "Não foi possível iniciar o Geode: " + error.message
            status.setTextColor(0xFFFF8A80.toInt())
        }
    }
}
