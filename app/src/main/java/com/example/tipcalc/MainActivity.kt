package com.example.tipcalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tipcalc.ui.theme.TipCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TipCalcTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TipCalcScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun TipCalcScreen(modifier: Modifier = Modifier) {
    var billInput by remember { mutableStateOf("") }
    var dishesInput by remember { mutableStateOf("") }
    var tipPercent by remember { mutableStateOf(10f) }
    var discountPercent by remember { mutableStateOf(0) }
    var resultText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Сумма счёта",
            )
            Spacer(modifier = Modifier.width(12.dp))

            TextField(
                value = billInput,
                onValueChange = {
                    billInput = it
                    resultText = ""
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.width(140.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Количество блюд",
            )
            Spacer(modifier = Modifier.width(12.dp))

            TextField(
                value = dishesInput,
                onValueChange = { value ->
                    dishesInput = value
                    resultText = ""
                    val dishes = value.toIntOrNull()
                    discountPercent = when {
                        dishes == null || dishes <= 0 -> 0
                        dishes in 1..2 -> 3
                        dishes in 3..5 -> 5
                        dishes in 6..10 -> 7
                        else -> 10
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(90.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Чаевые:")
        Slider(
            value = tipPercent,
            onValueChange = {
                tipPercent = it
                resultText = ""},
            valueRange = 0f..25f,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("0")
            Text("25")
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Text(text = "Скидка:")
            Spacer(modifier = Modifier.width(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(3, 5, 7, 10).forEach { percent ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = discountPercent == percent,
                            onClick = null,
                            enabled = false
                        )
                        Text("$percent%")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val bill = billInput.replace(',', '.').toDoubleOrNull()
                val dishes = dishesInput.toIntOrNull()

                if (bill == null || bill <= 0.0) {
                    resultText = "Ошибка: введите корректную сумму счёта"
                } else if (dishes == null || dishes <= 0) {
                    resultText = "Ошибка: введите корректное количество блюд"
                } else {
                    val discountAmount = bill * discountPercent / 100.0
                    val billAfterDiscount = bill - discountAmount
                    val tipAmount = billAfterDiscount * tipPercent / 100.0
                    val total = billAfterDiscount + tipAmount

                    resultText = buildString {
                        append("Скидка ($discountPercent%): ${"%.2f".format(discountAmount)}\n")
                        append("Чаевые (${tipPercent.toInt()}%): ${"%.2f".format(tipAmount)}\n")
                        append("Итого: ${"%.2f".format(total)}")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Рассчитать")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = resultText, fontSize = 20.sp)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TipCalcPreview() {
    TipCalcTheme {
        TipCalcScreen()
    }
}