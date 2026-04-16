package org.example.project

import Buscaminas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import buscaminas.composeapp.generated.resources.Res
import buscaminas.composeapp.generated.resources.bomba_hud
import buscaminas.composeapp.generated.resources.celda_vacia_hud
import buscaminas.composeapp.generated.resources.marca_hud
import buscaminas.composeapp.generated.resources.numero_1_hud
import buscaminas.composeapp.generated.resources.numero_2_hud
import buscaminas.composeapp.generated.resources.numero_3_hud
import buscaminas.composeapp.generated.resources.numero_4_hud
import buscaminas.composeapp.generated.resources.numero_5_hud
import buscaminas.composeapp.generated.resources.numero_6_hud
import buscaminas.composeapp.generated.resources.numero_7_hud
import buscaminas.composeapp.generated.resources.numero_8_hud
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import java.time.Duration
import java.time.Instant

private val fondoSuperior = Color(0xFF06101A)
private val fondoInferior = Color(0xFF0D2230)
private val panelColor = Color(0xCC10202D)
private val panelSecundario = Color(0x99162533)
private val acentoCian = Color(0xFF5AD6EA)
private val acentoCoral = Color(0xFFFF8C6A)
private val textoClaro = Color(0xFFF2FBFF)
private val textoSuave = Color(0xFFB7CCD9)
private val textoError = Color(0xFFFF7D69)

@Composable
private fun FondoPantalla(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(fondoSuperior, fondoInferior)
                )
            )
    ) {
        content()
    }
}

private fun Modifier.panel(acento: Color = acentoCian): Modifier {
    val forma = RoundedCornerShape(18.dp)
    return this
        .background(panelColor, forma)
        .border(1.5.dp, acento.copy(alpha = 0.75f), forma)
        .padding(20.dp)
}

private fun Modifier.panelSecundario(acento: Color = acentoCian): Modifier {
    val forma = RoundedCornerShape(14.dp)
    return this
        .background(panelSecundario, forma)
        .border(1.dp, acento.copy(alpha = 0.55f), forma)
        .padding(12.dp)
}

@Composable
fun veredictoEstado(obj: Buscaminas): String {
    return when (obj.estadoPartida()) {
        "V" -> "Has ganado: has descubierto todas las casillas seguras."
        "D" -> "Has perdido la partida."
        else -> "Continua el juego."
    }
}

@Composable
fun introduccion() = """
Bienvenido al Buscaminas.

Objetivo:
- Destapa todas las casillas seguras.
- Evita las minas ocultas.

Como se juega:
- El tablero se crea con filas, columnas y un numero de minas.
- Al destapar una casilla segura, veras cuantas minas hay en las 8 casillas adyacentes.
- Si en una casilla no hay minas cerca, se abriran automaticamente las zonas vecinas.
- Si destapas una mina, la partida termina.
""".trimIndent()

@Composable
fun intro() {
    var movimiento by remember { mutableStateOf("inicio") }
    var objBuscaminas by remember { mutableStateOf<Buscaminas?>(null) }

    when (movimiento) {
        "inicio" -> bienbenida { movimiento = "configuracionPartida" }
        "configuracionPartida" -> configuracion(
            juego = { nuevoBuscaminas ->
                objBuscaminas = nuevoBuscaminas
                movimiento = "juego"
            },
            bienbenida = { movimiento = "inicio" },
        )
        "juego" -> {
            objBuscaminas?.let { partida ->
                juego(
                    configuracion = { movimiento = "configuracionPartida" },
                    inicio = { movimiento = "inicio" },
                    obj = partida,
                )
            }
        }
    }
}

@Composable
fun bienbenida(configuracion: () -> Unit) {
    MaterialTheme {
        FondoPantalla {
            Box(
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .panel(acentoCoral),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row {
                        Text(
                            text = introduccion(),
                            color = textoClaro,
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row {
                        Button(
                            onClick = configuracion,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = acentoCoral.copy(alpha = 0.2f),
                                contentColor = textoClaro,
                            ),
                        ) {
                            Text("configuracionPartida")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun configuracion(juego: (Buscaminas) -> Unit, bienbenida: () -> Unit) {
    var numeroFilas by remember { mutableStateOf("") }
    var numeroColumnas by remember { mutableStateOf("") }
    var nminas by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf<String?>(null) }

    fun crearBuscaminas(): Buscaminas {
        return Buscaminas(
            numeroFilas.toIntOrNull() ?: 9,
            numeroColumnas.toIntOrNull() ?: 9,
            nminas.toIntOrNull() ?: 16,
        )
    }

    fun confirmarPartida() {
        try {
            errorMensaje = null
            juego(crearBuscaminas())
        } catch (e: Negativo) {
            errorMensaje = e.message ?: "Numero de filas menor a 1!"
        } catch (e: MinasError) {
            errorMensaje = e.message ?: "Numero de minas igual o mayor al numero de celdas"
        }
    }

    MaterialTheme {
        FondoPantalla {
            Box(
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .panel(),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Configuracion",
                        color = textoClaro,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Numero de filas", color = textoSuave)
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .background(
                                        Color(0xFF132531),
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .padding(8.dp)
                                    .width(180.dp),
                            ) {
                                TextField(
                                    value = numeroFilas,
                                    onValueChange = {
                                        numeroFilas = it
                                        errorMensaje = null
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = TextFieldDefaults.textFieldColors(
                                        textColor = textoClaro,
                                        backgroundColor = Color.Transparent,
                                        cursorColor = acentoCian,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                    ),
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Numero de columnas", color = textoSuave)
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .background(
                                        Color(0xFF132531),
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .padding(8.dp)
                                    .width(180.dp),
                            ) {
                                TextField(
                                    value = numeroColumnas,
                                    onValueChange = {
                                        numeroColumnas = it
                                        errorMensaje = null
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = TextFieldDefaults.textFieldColors(
                                        textColor = textoClaro,
                                        backgroundColor = Color.Transparent,
                                        cursorColor = acentoCian,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                    ),
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Numero de minas", color = textoSuave)
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .background(
                                        Color(0xFF132531),
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .padding(8.dp)
                                    .width(180.dp),
                            ) {
                                TextField(
                                    value = nminas,
                                    onValueChange = {
                                        nminas = it
                                        errorMensaje = null
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = TextFieldDefaults.textFieldColors(
                                        textColor = textoClaro,
                                        backgroundColor = Color.Transparent,
                                        cursorColor = acentoCian,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                    ),
                                )
                            }
                        }
                    }

                    if (errorMensaje != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .panelSecundario(acentoCoral),
                        ) {
                            Text(
                                text = errorMensaje ?: "",
                                color = textoError,
                            )
                        }
                    }

                    Button(
                        onClick = { confirmarPartida() },
                        modifier = Modifier
                            .width(180.dp)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = acentoCian.copy(alpha = 0.2f),
                            contentColor = textoClaro,
                        ),
                    ) {
                        Text("Confirmar")
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Button(
                            onClick = { confirmarPartida() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = acentoCoral.copy(alpha = 0.2f),
                                contentColor = textoClaro,
                            ),
                        ) {
                            Text("Empezar")
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column {
                        Button(
                            onClick = bienbenida,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = acentoCian.copy(alpha = 0.2f),
                                contentColor = textoClaro,
                            ),
                        ) {
                            Text("atras")
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                }
            }
        }
    }
}

private fun recursoCelda(celda: Buscaminas.CeldaVista): DrawableResource? = when {
    celda.muestraMina -> Res.drawable.bomba_hud
    celda.marcada -> Res.drawable.marca_hud
    !celda.destapada -> null
    celda.numero == "-" -> Res.drawable.celda_vacia_hud
    celda.numero == "1" -> Res.drawable.numero_1_hud
    celda.numero == "2" -> Res.drawable.numero_2_hud
    celda.numero == "3" -> Res.drawable.numero_3_hud
    celda.numero == "4" -> Res.drawable.numero_4_hud
    celda.numero == "5" -> Res.drawable.numero_5_hud
    celda.numero == "6" -> Res.drawable.numero_6_hud
    celda.numero == "7" -> Res.drawable.numero_7_hud
    celda.numero == "8" -> Res.drawable.numero_8_hud
    else -> null
}

private fun colorCelda(celda: Buscaminas.CeldaVista): Color = when {
    !celda.destapada -> Color(0xFF1A232D)
    celda.muestraMina -> Color(0xFF301A1A)
    else -> Color(0xFFF4F8FB)
}

private fun textoTiempoRestante(restante: Duration): String {
    val totalSegundos = restante.seconds.coerceAtLeast(0)
    val minutos = totalSegundos / 60
    val segundos = totalSegundos % 60
    return "%02d:%02d".format(minutos, segundos)
}

@Composable
fun juego(configuracion: () -> Unit, inicio: () -> Unit, obj: Buscaminas) {
    var modo by remember { mutableStateOf("J") }
    var celdas by remember { mutableStateOf(obj.tableroVisible()) }
    val inicioPartida = remember(obj) { Instant.now() }
    val limiteTiempo = remember(inicioPartida) { inicioPartida.plus(Duration.ofMinutes(10)) }
    var tiempoRestante by remember(obj) { mutableStateOf(Duration.ofMinutes(10)) }

    LaunchedEffect(obj) {
        while (obj.estadoPartida().isEmpty()) {
            val restante = Duration.between(Instant.now(), limiteTiempo)
            if (restante.isNegative || restante.isZero) {
                tiempoRestante = Duration.ZERO
                obj.perderPorTiempo()
                celdas = obj.tableroVisible()
                break
            }

            tiempoRestante = restante
            delay(1000)
        }
    }

    MaterialTheme {
        FondoPantalla {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .panel(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Tiempo: ${textoTiempoRestante(tiempoRestante)}",
                        color = textoClaro,
                    )
                    if (tiempoRestante <= Duration.ofMinutes(2) && obj.estadoPartida().isEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Quedan 2 minutos",
                            color = acentoCoral,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = veredictoEstado(obj),
                        color = textoSuave,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    repeat(obj.filas) { fila ->
                        Row {
                            repeat(obj.columa) { columna ->
                                val celda = celdas[fila][columna]
                                val recurso = recursoCelda(celda)

                                Box(
                                    modifier = Modifier
                                        .padding(2.dp)
                                        .background(
                                            color = colorCelda(celda),
                                            shape = RoundedCornerShape(10.dp),
                                        )
                                        .size(56.dp)
                                        .border(
                                            width = 2.dp,
                                            color = if (celda.destapada) acentoCoral.copy(alpha = 0.4f) else acentoCian,
                                            shape = RoundedCornerShape(10.dp),
                                        )
                                        .clickable {
                                            obj.accion(modo, fila, columna)
                                            celdas = obj.tableroVisible()
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (recurso != null) {
                                        Image(
                                            painter = painterResource(recurso),
                                            contentDescription = null,
                                            modifier = Modifier.size(36.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(
                        modifier = Modifier.panelSecundario(
                            if (modo == "B") acentoCoral else acentoCian
                        )
                    ) {
                        Text(
                            text = if (modo == "B") "Modo actual: marca" else "Modo actual: destapar",
                            color = textoClaro,
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Box {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row {
                                Spacer(modifier = Modifier.height(40.dp))
                                Button(
                                    onClick = { modo = "B" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = acentoCoral.copy(alpha = 0.2f),
                                        contentColor = textoClaro,
                                    ),
                                ) {
                                    Text("Colocar Marca")
                                }
                                Spacer(modifier = Modifier.width(40.dp))
                                Button(
                                    onClick = { modo = "J" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = acentoCian.copy(alpha = 0.2f),
                                        contentColor = textoClaro,
                                    ),
                                ) {
                                    Text("Destapar casilla")
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Button(
                            onClick = configuracion,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = acentoCian.copy(alpha = 0.2f),
                                contentColor = textoClaro,
                            ),
                        ) {
                            Text("Configurar")
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column {
                        Button(
                            onClick = inicio,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = acentoCoral.copy(alpha = 0.2f),
                                contentColor = textoClaro,
                            ),
                        ) {
                            Text("atras")
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                }
            }
        }
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Buscaminas",
    ) {
        Surface {
            intro()
        }
    }
}
