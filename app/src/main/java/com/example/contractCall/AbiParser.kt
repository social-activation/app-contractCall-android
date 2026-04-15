package com.example.contractCall

import org.json.JSONArray
import org.json.JSONObject

object AbiParser {

    fun parseFunctions(abiJson: String): List<AbiFunction> {
        if (abiJson.isBlank()) return emptyList()

        val abiArray = JSONArray(abiJson)
        val functions = mutableListOf<AbiFunction>()

        for (i in 0 until abiArray.length()) {
            val item = abiArray.optJSONObject(i) ?: continue
            if (item.optString("type") != "function") continue

            val name = item.optString("name")
            val stateMutability = item.optString("stateMutability", null)

            val inputsJson = item.optJSONArray("inputs") ?: JSONArray()
            val inputs = mutableListOf<AbiInput>()

            for (j in 0 until inputsJson.length()) {
                val input = inputsJson.optJSONObject(j) ?: continue
                inputs.add(
                    AbiInput(
                        name = input.optString("name"),
                        type = input.optString("type")
                    )
                )
            }

            functions.add(
                AbiFunction(
                    type = "function",
                    name = name,
                    stateMutability = stateMutability,
                    inputs = inputs
                )
            )
        }

        return functions
    }

    fun findFunctionBySignature(
        abiJson: String,
        functionSignature: String
    ): AbiFunction? {
        val functions = parseFunctions(abiJson)
        return functions.firstOrNull { buildSignature(it) == functionSignature }
    }

    fun buildSignature(function: AbiFunction): String {
        val params = function.inputs.joinToString(",") { it.type }
        return "${function.name}($params)"
    }
}