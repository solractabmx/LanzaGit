package com.solractabmx.lanzagit

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LanzaGitHome()
                }
            }
        }
    }
}

@Composable
private fun LanzaGitHome() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var imported by remember { mutableStateOf<ImportResult?>(null) }
    var status by remember { mutableStateOf("Selecciona una carpeta o un archivo ZIP para comenzar.") }
    var isImporting by remember { mutableStateOf(false) }

    fun startImport(block: suspend () -> ImportResult) {
        scope.launch {
            isImporting = true
            status = "Preparando archivos..."
            imported = null
            try {
                imported = block()
                val count = imported?.files?.size ?: 0
                status = "Importación completada: $count archivos listos para revisar."
            } catch (error: Exception) {
                status = error.message ?: "No se pudo importar el contenido."
            } finally {
                isImporting = false
            }
        }
    }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Algunos proveedores no permiten conservar el permiso; se lee inmediatamente.
            }
            startImport {
                ImportManager.importFolder(context, context.contentResolver, uri, context.cacheDir)
            }
        }
    }

    val zipPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "archivo.zip"
            startImport {
                ImportManager.importZip(context.contentResolver, uri, name, context.cacheDir)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("LanzaGit", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Prepara carpetas, archivos y ZIP para publicarlos en GitHub.",
            style = MaterialTheme.typography.bodyLarge
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Nuevo envío", style = MaterialTheme.typography.titleLarge)
                Text("Elige una carpeta completa o un ZIP. LanzaGit conservará la estructura para que puedas revisarla antes de publicar.")
                Button(
                    onClick = { folderPicker.launch(null) },
                    enabled = !isImporting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Seleccionar carpeta")
                }
                OutlinedButton(
                    onClick = { zipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
                    enabled = !isImporting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Seleccionar archivo ZIP")
                }
                if (isImporting) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator()
                        Text("Importando y preparando vista previa...")
                    }
                }
            }
        }

        Text(status, style = MaterialTheme.typography.bodyMedium)

        imported?.let { result ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Vista previa", style = MaterialTheme.typography.titleLarge)
                    Text("Origen: ${result.sourceName}")
                    Text("${result.files.size} archivos · ${formatBytes(result.totalBytes)}")
                    Text("Estructura detectada", style = MaterialTheme.typography.titleMedium)
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(result.files, key = { it.relativePath }) { file ->
                            Column {
                                Text(file.relativePath, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    formatBytes(file.sizeBytes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Text(
                        "Los archivos están preparados temporalmente en el teléfono. La publicación en GitHub será el siguiente módulo.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            "Seguridad: importación limitada a 5,000 archivos y 500 MB expandidos. Los ZIP con rutas que intentan salir de la carpeta se rechazan.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val units = arrayOf("KB", "MB", "GB")
    var value = bytes.toDouble()
    var unit = -1
    do {
        value /= 1024.0
        unit++
    } while (value >= 1024 && unit < units.lastIndex)
    return String.format(Locale.getDefault(), "%.1f %s", value, units[unit])
}
