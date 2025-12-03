package com.example.gatooo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.gatooo.ui.theme.GatoooTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GatoooTheme {
                AppGato()
            }
        }
    }
}

@Composable
fun AppGato() {
    var pantallaActual by remember { mutableStateOf("login") }
    var usuarioActual by remember { mutableStateOf("") }

    when (pantallaActual) {
        "login" -> {
            PantallaLogin(
                onLoginExitoso = { usuario ->
                    usuarioActual = usuario
                    pantallaActual = "juego"
                }
            )
        }
        "juego" -> {
            PantallaJuego(
                jugador1 = usuarioActual,
                onCerrarSesion = {
                    usuarioActual = ""
                    pantallaActual = "login"
                },
                onVerHistorial = {
                    pantallaActual = "historial"
                }
            )
        }
        "historial" -> {
            PantallaHistorial(
                onVolver = {
                    pantallaActual = "juego"
                }
            )
        }
    }
}