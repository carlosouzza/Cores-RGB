package com.example.apprgb

import android.graphics.Color.parseColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.apprgb.ui.theme.AppRgbTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppRgbTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RgbScreen()
                }
            }
        }
    }
}

@Composable
fun RgbScreen() {

    val red = remember { mutableStateOf("") }
    val green = remember { mutableStateOf("") }
    val blue = remember { mutableStateOf("") }

    val displayColor = remember { mutableStateOf(Color.White) }
    val errorMessage = remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text("Cores RGB", style = MaterialTheme.typography.headlineSmall)

        Text("Digite 2 valores hex (0-9, A-F) para cada cor")


        HexField("Vermelho (RR)", red.value) {
            red.value = sanitizeHexInput(it)
        }

        HexField("Verde (GG)", green.value) {
            green.value = sanitizeHexInput(it)
        }

        HexField("Azul (BB)", blue.value) {
            blue.value = sanitizeHexInput(it)
        }


        Button(
            onClick = {

                val isValid =
                    isValidHex2(red.value) &&
                            isValidHex2(green.value) &&
                            isValidHex2(blue.value)

                if (!isValid) {
                    errorMessage.value = "Preencha todos com 2 dígitos hex!"
                    return@Button
                }

                val colorString = "#${red.value}${green.value}${blue.value}".uppercase()

                try {
                    displayColor.value = Color(parseColor(colorString))
                    errorMessage.value = null
                } catch (e: Exception) {
                    errorMessage.value = "Cor inválida!"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Criar cor RGB")
        }


        if (errorMessage.value != null) {
            Text(errorMessage.value!!, color = MaterialTheme.colorScheme.error)
        } else {
            Text("Código: #${red.value}${green.value}${blue.value}".uppercase())
        }


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(displayColor.value, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {

        }
    }
}

@Composable
fun HexField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
        modifier = Modifier.fillMaxWidth()
    )
}


fun isValidHex2(input: String): Boolean {
    return input.length == 2 &&
            input.all {
                it in '0'..'9' ||
                        it in 'A'..'F' ||
                        it in 'a'..'f'
            }
}


fun sanitizeHexInput(input: String): String {
    return input.filter {
        it in '0'..'9' ||
                it in 'A'..'F' ||
                it in 'a'..'f'
    }.take(2)
}