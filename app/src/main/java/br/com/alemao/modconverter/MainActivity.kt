package br.com.alemao.modconverter

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var extractButton: Button
    private var selectedUri: Uri? = null
    private var nativeAvailable = false

    companion object {
        private const val REQUEST_MOD = 1001
    }

    private external fun extractScs(inputPath: String, outputPath: String): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        nativeAvailable = try {
            System.loadLibrary("scsbridge")
            true
        } catch (e: UnsatisfiedLinkError) {
            false
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "Alemão Mod Converter"
            textSize = 25f
        }

        val selectButton = Button(this).apply {
            text = "Selecionar mod ETS2 (.SCS)"
        }

        extractButton = Button(this).apply {
            text = "Extrair mod"
            isEnabled = false
        }

        status = TextView(this).apply {
            text = if (nativeAvailable) {
                "Motor SCS carregado. Selecione um arquivo."
            } else {
                "Biblioteca nativa não carregada."
            }
            textSize = 16f
        }

        layout.addView(title)
        layout.addView(selectButton)
        layout.addView(extractButton)
        layout.addView(status)

        setContentView(layout)

        selectButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            startActivityForResult(intent, REQUEST_MOD)
        }

        extractButton.setOnClickListener {
            extractSelectedMod()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_MOD && resultCode == RESULT_OK) {
            selectedUri = data?.data
            extractButton.isEnabled = selectedUri != null && nativeAvailable
            status.text = if (selectedUri != null) {
                "Mod selecionado. Pronto para extrair."
            } else {
                "Nenhum arquivo selecionado."
            }
        }
    }

    private fun extractSelectedMod() {
        val uri = selectedUri ?: return

        if (!nativeAvailable) {
            status.text = "Motor SCS não está disponível."
            return
        }

        extractButton.isEnabled = false
        status.text = "Extraindo mod..."

        Thread {
            try {
                val input = File(cacheDir, "mod_selecionado.scs")

                val source = contentResolver.openInputStream(uri)
                    ?: throw Exception("Não foi possível abrir o arquivo.")

                source.use { stream ->
                    FileOutputStream(input).use { output ->
                        stream.copyTo(output)
                    }
                }

                val base = getExternalFilesDir(null) ?: filesDir
                val output = File(
                    base,
                    "ModsExtraidos/${System.currentTimeMillis()}"
                )

                output.mkdirs()

                val result = extractScs(
                    input.absolutePath,
                    output.absolutePath
                )

                runOnUiThread {
                    status.text = "$result\nPasta: ${output.absolutePath}"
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
}
