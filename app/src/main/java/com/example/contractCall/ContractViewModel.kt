package com.example.contractCall

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import com.example.contractCall.BuildConfig

class ContractViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var selectedFunction: AbiFunction? = null

    init {
        loadConfig()
    }

    private fun loadConfig() {
        val contractAddress = BuildConfig.CONTRACT_ADDRESS
        val network = BuildConfig.ETH_NETWORK
        val functionSignature = BuildConfig.FUNCTION_SIGNATURE
        val abiJson = BuildConfig.CONTRACT_ABI_JSON

        if (contractAddress.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Missing CONTRACT_ADDRESS in local.properties"
            )
            return
        }

        if (functionSignature.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Missing FUNCTION_SIGNATURE in local.properties"
            )
            return
        }

        if (abiJson.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Missing CONTRACT_ABI_JSON in local.properties"
            )
            return
        }

        val function = try {
            AbiParser.findFunctionBySignature(abiJson, functionSignature)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Failed to parse ABI: ${e.message}"
            )
            return
        }

        if (function == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Function not found in ABI: $functionSignature"
            )
            return
        }

        selectedFunction = function

        _uiState.value = UiState(
            contractAddress = contractAddress,
            network = network,
            functionSignature = functionSignature,
            functionName = function.name,
            stateMutability = function.stateMutability.orEmpty(),
            fields = function.inputs.mapIndexed { index, input ->
                FunctionFieldState(
                    name = input.name.ifBlank { "arg$index" },
                    type = input.type
                )
            }
        )
    }

    fun updateField(index: Int, value: String) {
        val currentFields = _uiState.value.fields.toMutableList()
        if (index !in currentFields.indices) return

        currentFields[index] = currentFields[index].copy(value = value)

        _uiState.value = _uiState.value.copy(
            fields = currentFields,
            errorMessage = null
        )
    }

    fun buildTransactionPreview() {
        val function = selectedFunction ?: return

        try {
            val encodedData = FunctionEncoderUtil.encodeFunctionCall(
                function = function,
                fieldValues = _uiState.value.fields
            )

            val preview = JSONObject().apply {
                put("to", _uiState.value.contractAddress)
                put("network", _uiState.value.network)
                put("functionSignature", _uiState.value.functionSignature)
                put("data", encodedData)
                put("value", "0x0")
            }.toString(2)

            _uiState.value = _uiState.value.copy(
                encodedData = encodedData,
                transactionPreview = preview,
                errorMessage = null
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Failed to encode function call: ${e.message}"
            )
        }
    }
}