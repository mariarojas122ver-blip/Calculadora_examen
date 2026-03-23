package edu.itsco.calculadoraexamen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                PantallaCalc()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCalc() {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Calculadora") }) }
    ) { paddingValues ->
        CuerpoCalc(modifier = Modifier.padding(paddingValues))
    }
}

@Composable
fun CuerpoCalc(modifier: Modifier = Modifier) {

    var pantalla by remember { mutableStateOf("0") }
    var numero1  by remember { mutableStateOf("") }
    var numero2  by remember { mutableStateOf("") }
    var operador by remember { mutableStateOf("") }
    var nuevaOp  by remember { mutableStateOf(false) }

    fun presionarNumero(valor: String) {
        if (nuevaOp) {
            pantalla = valor
            nuevaOp = false
        } else {
            pantalla = if (pantalla == "0") valor else pantalla + valor
        }
    }

    fun presionarOperador(op: String) {
        numero1  = pantalla
        operador = op
        nuevaOp  = true
    }

    fun calcular() {
        numero2 = pantalla
        val n1 = numero1.toDoubleOrNull() ?: return
        val n2 = numero2.toDoubleOrNull() ?: return
        val resultado = when (operador) {
            "+"  -> n1 + n2
            "-"  -> n1 - n2
            "×"  -> n1 * n2
            "÷"  -> if (n2 != 0.0) n1 / n2 else { pantalla = "Error"; return }
            else -> return
        }
        pantalla = if (resultado == resultado.toLong().toDouble()) {
            resultado.toLong().toString()
        } else {
            resultado.toString()
        }
        numero1 = pantalla; numero2 = ""; operador = ""; nuevaOp = true
    }

    fun aplicarPorcentaje() {
        val n = pantalla.toDoubleOrNull() ?: return

        val resultado = if (numero1.isNotEmpty() && operador.isNotEmpty()) {
            // Hay operación pendiente: calcula % relativo al primer número
            // Ej: 78 - 2% → 2% de 78 = 1.56 → queda 1.56 en pantalla para operar
            val n1 = numero1.toDoubleOrNull() ?: return
            n1 * n / 100.0
        } else {
            // Sin operación previa: simplemente divide entre 100
            n / 100.0
        }

        pantalla = if (resultado == resultado.toLong().toDouble()) {
            resultado.toLong().toString()
        } else {
            resultado.toString()
        }
        nuevaOp = false
    }

    fun limpiarTodo() {
        pantalla = "0"; numero1 = ""; numero2 = ""; operador = ""; nuevaOp = false
    }

    fun borrarUltimo() {
        pantalla = if (pantalla.length <= 1) "0" else pantalla.dropLast(1)
    }

    val cOper = MaterialTheme.colorScheme.primary
    val cFunc = MaterialTheme.colorScheme.secondary
    val cNum  = MaterialTheme.colorScheme.surfaceVariant
    val cTNum = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Text(
                    text = pantalla,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                    maxLines = 1
                )
            }

            FilaCalc {
                BtnCalc("C",  cFunc, Color.White) { limpiarTodo() }
                BtnCalc("⌫",  cFunc, Color.White) { borrarUltimo() }
                BtnCalc("%",  cFunc, Color.White) { aplicarPorcentaje() }
                BtnCalc("÷", cOper, Color.White)  { presionarOperador("÷") }
            }
            FilaCalc {
                BtnCalc("7", cNum, cTNum) { presionarNumero("7") }
                BtnCalc("8", cNum, cTNum) { presionarNumero("8") }
                BtnCalc("9", cNum, cTNum) { presionarNumero("9") }
                BtnCalc("×", cOper, Color.White) { presionarOperador("×") }
            }
            FilaCalc {
                BtnCalc("4", cNum, cTNum) { presionarNumero("4") }
                BtnCalc("5", cNum, cTNum) { presionarNumero("5") }
                BtnCalc("6", cNum, cTNum) { presionarNumero("6") }
                BtnCalc("-", cOper, Color.White) { presionarOperador("-") }
            }
            FilaCalc {
                BtnCalc("1", cNum, cTNum) { presionarNumero("1") }
                BtnCalc("2", cNum, cTNum) { presionarNumero("2") }
                BtnCalc("3", cNum, cTNum) { presionarNumero("3") }
                BtnCalc("+", cOper, Color.White) { presionarOperador("+") }
            }
            FilaCalc {
                BtnCalc("+/-", cNum, cTNum) {
                    pantalla = if (pantalla.startsWith("-")) pantalla.substring(1) else "-$pantalla"
                }
                BtnCalc("0", cNum, cTNum) { presionarNumero("0") }
                BtnCalc(".", cNum, cTNum) {
                    if (!pantalla.contains(".")) presionarNumero(".")
                }
                BtnCalc("=", cOper, Color.White) { calcular() }
            }
        }
    }
}

@Composable
fun FilaCalc(contenido: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = contenido
    )
}

@Composable
fun RowScope.BtnCalc(
    texto: String,
    colorFondo: Color,
    colorTexto: Color,
    alTocar: () -> Unit
) {
    Button(
        onClick = alTocar,
        modifier = Modifier.weight(1f).aspectRatio(1f),
        colors = ButtonDefaults.buttonColors(containerColor = colorFondo)
    ) {
        Text(
            text = texto,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = colorTexto
        )
    }
}