package com.example.gatooo

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun PantallaJuego(
    jugador1: String,
    onCerrarSesion: () -> Unit,
    onVerHistorial: () -> Unit
) {
    var jugador2 by remember { mutableStateOf("") }
    var juegoIniciado by remember { mutableStateOf(false) }
    var tablero by remember { mutableStateOf(List(9) { "" }) }
    var turnoActual by remember { mutableStateOf("X") }
    var ganador by remember { mutableStateOf("") }
    var mensajeResultado by remember { mutableStateOf("") }
    var mostrarMenu by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val todosLosUsuarios = listOf("angel", "carlo", "isra", "ernesto")

    val colores = listOf(
        Color.Red.copy(alpha = 0.9f),
        Color.Blue.copy(alpha = 0.9f),
    )

    fun verificarGanador(): String {
        val combinaciones = listOf(
            listOf(0, 1, 2),
            listOf(3, 4, 5),
            listOf(6, 7, 8),
            listOf(0, 3, 6),
            listOf(1, 4, 7),
            listOf(2, 5, 8),
            listOf(0, 4, 8),
            listOf(2, 4, 6)
        )

        for (combo in combinaciones) {
            val pos1 = tablero[combo[0]]
            val pos2 = tablero[combo[1]]
            val pos3 = tablero[combo[2]]

            if (pos1.isNotEmpty() && pos1 == pos2 && pos2 == pos3) {
                return pos1
            }
        }

        if (tablero.all { it.isNotEmpty() }) {
            return "Empate"
        }

        return ""
    }

    fun guardarResultado(nombreGanador: String) {
        val sharedPref = context.getSharedPreferences("historial_juegos", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        val historialActual = sharedPref.getString("historial", "") ?: ""
        val nuevoRegistro = "$jugador1|$jugador2|$nombreGanador"
        val nuevoHistorial = if (historialActual.isEmpty()) {
            nuevoRegistro
        } else {
            "$historialActual;$nuevoRegistro"
        }
        editor.putString("historial", nuevoHistorial)
        editor.apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colores))
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = jugador1,
            onValueChange = {},
            label = { Text("Jugador 1 (X)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = false
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = jugador2,
                onValueChange = {},
                label = { Text("Jugador 2 (O)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !juegoIniciado) {
                        mostrarMenu = true
                    },
                enabled = false,
                trailingIcon = {
                    if (!juegoIniciado) {
                        Text("🔽")
                    }
                }
            )

            DropdownMenu(
                expanded = mostrarMenu,
                onDismissRequest = { mostrarMenu = false }
            ) {
                todosLosUsuarios.forEach { usuario ->
                    if (usuario != jugador1) {
                        DropdownMenuItem(
                            text = { Text(usuario) },
                            onClick = {
                                jugador2 = usuario
                                mostrarMenu = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (fila in 0..2) {
                Row {
                    for (columna in 0..2) {
                        val posicion = fila * 3 + columna
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .border(3.dp, color = Color.Black)
                                .clickable(
                                    enabled = juegoIniciado &&
                                            tablero[posicion].isEmpty() &&
                                            ganador.isEmpty()
                                ) {
                                    val nuevoTablero = tablero.toMutableList()
                                    nuevoTablero[posicion] = turnoActual
                                    tablero = nuevoTablero
                                    val resultado = verificarGanador()
                                    if (resultado.isNotEmpty()) {
                                        ganador = resultado

                                        if (resultado == "Empate") {
                                            guardarResultado("Empate")
                                            mensajeResultado = "Empate"
                                        } else if (resultado == "X") {
                                            guardarResultado(jugador1)
                                            mensajeResultado = "Gano: $jugador1 || Perdio: $jugador2 "
                                        } else {
                                            guardarResultado(jugador2)
                                            mensajeResultado = "Gano: $jugador2 || Perdio: $jugador1 "
                                        }

                                        kotlinx.coroutines.MainScope().launch {
                                            kotlinx.coroutines.delay(3000)
                                            juegoIniciado = false
                                            tablero = List(9) { "" }
                                            turnoActual = "X"
                                            ganador = ""
                                            jugador2 = ""
                                            mensajeResultado = ""
                                        }
                                    } else {
                                        turnoActual = if (turnoActual == "X") "O" else "X"
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tablero[posicion],
                                fontSize = 50.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (tablero[posicion] == "X") Color.Red else Color.Blue
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (mensajeResultado.isNotEmpty()) {
            Text(
                text = mensajeResultado,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            )
        }

        if (juegoIniciado && ganador.isEmpty()) {
            Text(
                text = "Turno de: ${if (turnoActual == "X") jugador1 else jugador2}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (jugador2.isNotBlank()) {
                    juegoIniciado = true
                    tablero = List(9) { "" }
                    turnoActual = "X"
                    ganador = ""
                }
            },
            enabled = !juegoIniciado && jugador2.isNotBlank()
        ) {
            Text("Iniciar")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onVerHistorial() }
        ) {
            Text("Ver Historial")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onCerrarSesion() },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red
            )
        ) {
            Text("Cerrar sesion")
        }
    }
}