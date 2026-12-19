package com.solractabmx.lanzagit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("LanzaGit", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Prepara carpetas, archivos y ZIP para publicarlos en GitHub.",
            style = MaterialTheme.typography.bodyLarge
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nuevo envío", style = MaterialTheme.typography.titleLarge)
                Text("Selecciona una carpeta completa o un archivo ZIP. Podrás revisar su estructura antes de publicar.")
                Spacer(Modifier.height(4.dp))
                Button(onClick = { /* Se conectará al selector SAF en la siguiente etapa. */ }, modifier = Modifier.fillMaxWidth()) {
                    Text("Seleccionar carpeta (próximamente)")
                }
                OutlinedButton(onClick = { /* Se conectará al selector de ZIP en la siguiente etapa. */ }, modifier = Modifier.fillMaxWidth()) {
                    Text("Seleccionar ZIP (próximamente)")
                }
            }
        }
        Text("Estado: base inicial", style = MaterialTheme.typography.labelLarge)
        Text("La conexión con GitHub se añadirá con autenticación segura; no se almacenan tokens en el cliente.")
    }
}
