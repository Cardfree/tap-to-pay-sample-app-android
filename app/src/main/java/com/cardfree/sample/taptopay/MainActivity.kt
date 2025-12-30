package com.cardfree.sample.taptopay

import android.app.ComponentCaller
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cardfree.sample.taptopay.configuration.AppEnvironment
import com.cardfree.sample.taptopay.network.ApiClient
import com.cardfree.sample.taptopay.ui.theme.TapToPaySampleAppTheme

class MainActivity : ComponentActivity() {
    val viewModel = ContentViewModel(apiClient = ApiClient(context = this))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Load previous inputs/selected values from cache
        viewModel.loadFromCache(this)

        // Check for tap to pay response if any
        viewModel.handleDeepLinkResults(intent = intent)
        setContent {
            TapToPaySampleAppTheme {
                ContentView(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent, caller: ComponentCaller) {
        super.onNewIntent(intent, caller)
        viewModel.handleDeepLinkResults(intent = intent)
    }

    override fun onStart() {
        super.onStart()

        // Fetch external ip address
        viewModel.initIpAddress()
    }
}

@Composable
fun ContentView(viewModel: ContentViewModel) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        // Environment Picker
        Text("Environment", style = MaterialTheme.typography.titleMedium)
        EnvironmentPicker(
            selectedEnvironment = viewModel.selectedEnvironment,
        ) {
            viewModel.selectedEnvironment = it
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Payment Info
        Text("PAYMENT INFO", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = viewModel.amount,
            onValueChange = { viewModel.amount = it },
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = viewModel.storeId,
            onValueChange = { viewModel.storeId = it },
            label = { Text("Store ID") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = viewModel.orderId,
            onValueChange = { viewModel.orderId = it },
            label = { Text("Order ID (Optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Result Section
        Text("RESULT", style = MaterialTheme.typography.titleMedium)

        Text(
            viewModel.resultText,
            color = if (viewModel.isResultError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = Color.Gray,
                    shape = RoundedCornerShape(8.dp)
                )
                .fillMaxWidth()
                .defaultMinSize(minHeight = 100.dp)
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Submit Button
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Button(
                onClick = { viewModel.submit(context = context) },
                enabled = !viewModel.isLoading
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Send Request")
                }
            }
        }
    }
}

@Composable
fun EnvironmentPicker(
    selectedEnvironment: AppEnvironment,
    onEnvironmentSelected: (AppEnvironment) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(Color.LightGray, RoundedCornerShape(8.dp)),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AppEnvironment.entries.forEach { env ->
            val isSelected = env == selectedEnvironment
            Button(
                onClick = { onEnvironmentSelected(env) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (isSelected) Color.White else Color.Black
                ),
                shape = RoundedCornerShape(8.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .weight(1f)
            ) {
                Text(env.displayName)
            }
        }
    }
}
