package com.example.contractCall

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.contractCall.ui.theme.ContractCallTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ContractViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ContractCallTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Contract Function Caller",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        state.errorMessage?.let { error ->
                            Text(
                                text = "Error: $error",
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Text("Network: ${state.network}")
                        Text("Contract Address: ${state.contractAddress}")
                        Text("Function: ${state.functionSignature}")
                        Text("Mutability: ${state.stateMutability}")

                        if (state.fields.isNotEmpty()) {
                            HorizontalDivider()

                            Text(
                                text = "Function Inputs",
                                style = MaterialTheme.typography.titleMedium
                            )

                            state.fields.forEachIndexed { index, field ->
                                OutlinedTextField(
                                    value = field.value,
                                    onValueChange = { viewModel.updateField(index, it) },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("${field.name} (${field.type})") },
                                    singleLine = true
                                )
                            }

                            Button(
                                onClick = { viewModel.buildTransactionPreview() },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Text("Build Transaction")
                            }
                        }

                        if (state.encodedData.isNotBlank()) {
                            HorizontalDivider()
                            Text(
                                text = "Encoded Call Data",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = state.encodedData,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (state.transactionPreview.isNotBlank()) {
                            HorizontalDivider()
                            Text(
                                text = "Transaction Preview",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = state.transactionPreview,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}