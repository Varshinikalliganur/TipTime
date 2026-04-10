package com.example.tiptime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiptime.ui.theme.TipTimeTheme
import java.text.NumberFormat
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TipTimeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TipTimeLayout()
                }
            }
        }
    }
}

@Composable
fun TipTimeLayout() {

    var amountInput by rememberSaveable { mutableStateOf("") }
    var tipInput by rememberSaveable { mutableStateOf("") }
    var peopleInput by rememberSaveable { mutableStateOf("") }
    var roundUp by rememberSaveable { mutableStateOf(false) }

    var amountError by remember { mutableStateOf<String?>(null) }
    var tipError by remember { mutableStateOf<String?>(null) }
    var peopleError by remember { mutableStateOf<String?>(null) }

    var totalTip by rememberSaveable { mutableStateOf("$0.00") }
    var perPerson by rememberSaveable { mutableStateOf("$0.00") }

    Column(
        modifier = Modifier
            .padding(32.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = stringResource(R.string.calculate_tip),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .align(Alignment.Start)
        )

        // Bill Amount
        EditNumberField(
            label = R.string.bill_amount,
            leadingIcon = R.drawable.money,
            value = amountInput,
            onValueChanged = { amountInput = it },
            errorMessage = amountError
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tip Percentage
        EditNumberField(
            label = R.string.how_was_the_service,
            leadingIcon = R.drawable.percent,
            value = tipInput,
            onValueChanged = { tipInput = it },
            errorMessage = tipError
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Number of People
        EditNumberField(
            label = R.string.number_of_people,
            leadingIcon = R.drawable.people,
            value = peopleInput,
            onValueChanged = { peopleInput = it },
            errorMessage = peopleError
        )

        Spacer(modifier = Modifier.height(24.dp))

        RoundTheTipRow(
            roundUp = roundUp,
            onRoundUpChanged = { roundUp = it }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Calculate Button
        Button(
            onClick = {

                val amount = amountInput.toDoubleOrNull()
                val tipPercent = tipInput.toDoubleOrNull()
                val people = peopleInput.toIntOrNull()

                amountError = when {
                    amountInput.isBlank() -> "Bill cannot be empty"
                    amount == null -> "Invalid bill"
                    amount <= 0 -> "Must be greater than 0"
                    else -> null
                }

                tipError = when {
                    tipInput.isBlank() -> "Tip cannot be empty"
                    tipPercent == null -> "Invalid tip"
                    tipPercent < 0 -> "Cannot be negative"
                    else -> null
                }

                peopleError = when {
                    peopleInput.isBlank() -> "People cannot be empty"
                    people == null -> "Invalid number"
                    people <= 0 -> "Must be greater than 0"
                    else -> null
                }

                if (amountError == null && tipError == null && peopleError == null) {

                    var tip = amount!! * tipPercent!! / 100

                    if (roundUp) {
                        tip = ceil(tip)
                    }

                    val total = amount + tip
                    val split = total / people!!

                    totalTip = NumberFormat.getCurrencyInstance().format(tip)
                    perPerson = NumberFormat.getCurrencyInstance().format(split)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Total Tip: $totalTip",
            style = MaterialTheme.typography.displaySmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Per Person: $perPerson",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

@Composable
fun EditNumberField(
    @StringRes label: Int,
    @DrawableRes leadingIcon: Int,
    value: String,
    onValueChanged: (String) -> Unit,
    errorMessage: String?
) {
    Column {
        TextField(
            value = value,
            onValueChange = onValueChanged,
            label = { Text(stringResource(label)) },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = leadingIcon),
                    contentDescription = null
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = errorMessage != null,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun RoundTheTipRow(
    roundUp: Boolean,
    onRoundUpChanged: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stringResource(R.string.round_up_tip))

        Switch(
            checked = roundUp,
            onCheckedChange = onRoundUpChanged,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.End)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TipTimePreview() {
    TipTimeTheme {
        TipTimeLayout()
    }
}