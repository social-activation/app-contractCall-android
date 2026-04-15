package com.example.contractCall

data class UiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val contractAddress: String = "",
    val network: String = "",
    val functionSignature: String = "",
    val functionName: String = "",
    val stateMutability: String = "",
    val fields: List<FunctionFieldState> = emptyList(),
    val encodedData: String = "",
    val transactionPreview: String = ""
)