package com.example.contractCall

data class AbiFunction(
    val type: String,
    val name: String,
    val stateMutability: String?,
    val inputs: List<AbiInput>
)

data class AbiInput(
    val name: String,
    val type: String
)

data class FunctionFieldState(
    val name: String,
    val type: String,
    val value: String = ""
)