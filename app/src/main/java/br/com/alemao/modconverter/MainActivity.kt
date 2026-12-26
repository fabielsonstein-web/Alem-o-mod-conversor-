package br.com.alemao.modconverter

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.*
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var extractButton: Button
    private var selectedUri: Uri? = null

    private external fun extractScs(
        inputPath: String,
        outputPath: String
    ): String

    companion object {
        init {
            System.loadLibrary("scsbridge")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        val title = TextView(this).apply {
            text = "Alemão Mod Converter"
            textSize = 25f
        }

        val selectButton = Button(this).apply {
            text = "Selecionar mod (.SCS)"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    type = "*/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                startActivityForResult(intent, 100)
            }
        }

        status = TextView(this).apply {
            text = "Selecione um mod ETS2."
            textSize = 16f
        }

        extractButton = Button(this).apply {
            text = "Extrair mod"
            isEnabled = false
            setOnClickListener {
                extractMod()
            }
        }

        layout.addView(title)
        layout.addView(selectButton)
        layout.addView(status)
        layout.addView(extractButton)

        setContentView(layout)
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            selectedUri = data?.data
            extractButton.isEnabled = selectedUri != null
            status.text = "Mod selecionado. Pronto para extrair."
        }
    }

    private fun extractMod() {
        val uri = selectedUri ?: return

        extractButton.isEnabled = false
        status.text = "Preparando extração..."

        Thread {
            try {
                val input = File(cacheDir, "mod_selecionado.scs")

                contentResolver.openInputStream(uri).use { stream ->
                    requireNotNull(stream) {
                        "Não foi possível abrir o arquivo."
                    }
                    FileOutputStream(input).use { output ->
                        stream.copyTo(output)
                    }
                }

                val output = File(
                    getExternalFilesDir(null),
                    "ModsExtraidos/${System.currentTimeMillis()}"
                )

                val result = extractScs(
                    input.absolutePath,
                    output.absolutePath
                )

                runOnUiThread {
                    status.text = "$result\n\nPasta: ${output.absolutePath}"
                    extractButton.isEnabled = true
                }

            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Erro: ${e.message}"
                    extractButton.isEnabled = true
                }
            }
        }.start()
    }
}package br.com.alemao.modconverter

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.*
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var extractButton: Button
    private var selectedUri: Uri? = null

    private external fun extractScs(
        inputPath: String,
        outputPath: String
    ): String

    companion object {
        init {
            System.loadLibrary("scsbridge")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        val title = TextView(this).apply {
            text = "Alemão Mod Converter"
            textSize = 25f
        }

        val selectButton = Button(this).apply {
            text = "Selecionar mod (.SCS)"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    type = "*/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                startActivityForResult(intent, 100)
            }
        }

        status = TextView(this).apply {
            text = "Selecione um mod ETS2."
            textSize = 16f
        }

        extractButton = Button(this).apply {
            text = "Extrair mod"
            isEnabled = false
            setOnClickListener {
                extractMod()
            }
        }

        layout.addView(title)
        layout.addView(selectButton)
        layout.addView(status)
        layout.addView(extractButton)

        setContentView(layout)
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            selectedUri = data?.data
            extractButton.isEnabled = selectedUri != null
            status.text = "Mod selecionado. Pronto para extrair."
        }
    }

    private fun extractMod() {
        val uri = selectedUri ?: return

        extractButton.isEnabled = false
        status.text = "Preparando extração..."

        Thread {
            try {
                val input = File(cacheDir, "mod_selecionado.scs")

                contentResolver.openInputStream(uri).use { stream ->
                    requireNotNull(stream) {
                        "Não foi possível abrir o arquivo."
                    }
                    FileOutputStream(input).use { output ->
                        stream.copyTo(output)
                    }
                }

                val output = File(
                    getExternalFilesDir(null),
                    "ModsExtraidos/${System.currentTimeMillis()}"
                )

                val result = extractScs(
                    input.absolutePath,
                    output.absolutePath
                )

                runOnUiThread {
                    status.text = "$result\n\nPasta: ${output.absolutePath}"
                    extractButton.isEnabled = true
                }

            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Erro: ${e.message}"
                    extractButton.isEnabled = true
                }
            }
        }.start()
    }
}package br.com.alemao.modconverter

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.BufferedInputStream

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var details: TextView

	    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFFF2F4F1.toInt())
        }
        val title = TextView(this).apply {
            text = "Alemão Mod Converter"
            textSize = 25f
            setTextColor(0xFF183323.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 8)
        }
        val subtitle = TextView(this).apply {
            text = "ETS2 → Farming Simulator 22"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(0xFF526357.toInt())
            setPadding(0, 0, 0, 24)
        }
        val choose = Button(this).apply {
            text = "Selecionar mod (.SCS ou .ZIP)"
            setOnClickListener { openMod() }
        }
        status = TextView(this).apply {
            text = "Aguardando arquivo."
            textSize = 17f
            setTextColor(0xFF183323.toInt())
            setPadding(0, 24, 0, 8)
        }
        details = TextView(this).apply {
            text = "Esta versão inicial verifica o arquivo selecionado. A extração HashFS e a conversão de modelos serão adicionadas nas próximas etapas."
            textSize = 14f
            setTextColor(0xFF39443C.toInt())
            setPadding(0, 8, 0, 8)
        }
        val footer = TextView(this).apply {
            text = "Versão 0.1.0 • Base inicial do aplicativo"
            textSize = 12f
            setTextColor(0xFF718075.toInt())
            setPadding(0, 28, 0, 0)
        }
        root.addView(title, matchWrap())
        root.addView(subtitle, matchWrap())
        root.addView(choose, matchWrap())
        root.addView(status, matchWrap())
        root.addView(details, matchWrap())
        root.addView(footer, matchWrap())
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun openMod() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/zip", "application/octet-stream"))
        }
        startActivityForResult(intent, REQUEST_MOD)
    }

    @Deprecated("Deprecated by Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_MOD || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: SecurityException) {
        }
        } catch (_: SecurityException) {
            // Continua usando a permissão temporária desta seleção.
        }
        inspectFile(uri)
    }

    private fun inspectFile(uri: Uri) {
        try {
            val name = queryName(uri)
            val header = contentResolver.openInputStream(uri)?.use { input ->
                BufferedInputStream(input).use { stream ->
                    val bytes = ByteArray(4)
                    val count = stream.read(bytes)
                    if (count < 4) bytes.copyOf(count.coerceAtLeast(0)) else bytes
                }
            } ?: byteArrayOf()
            val signature = header.toString(Charsets.US_ASCII)
            val kind = when {
                signature.startsWith("SCS#") -> "Arquivo SCS (HashFS) identificado"
                header.size >= 2 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte() -> "Arquivo ZIP identificado"
                else -> "Formato não identificado pelo cabeçalho"
            }
            status.text = kind
            details.text = "Nome: $name\nAssinatura inicial: ${header.joinToString(" ") { "%02X".format(it) }}\n\nAnálise de cabeçalho concluída. Nenhuma conversão foi executada nesta versão."
        } catch (e: Exception) {
            status.text = "Não foi possível ler o arquivo."
            details.text = e.message ?: "Erro desconhecido"
        }
    }

    private fun queryName(uri: Uri): String {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && index >= 0) return cursor.getString(index)
        }
        return uri.lastPathSegment ?: "arquivo selecionado"
    }

    companion object { private const val REQUEST_MOD = 1001 }
}


