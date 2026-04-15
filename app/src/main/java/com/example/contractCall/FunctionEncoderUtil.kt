package com.example.contractCall

import org.json.JSONArray
import org.json.JSONObject

object FunctionEncoderUtil {

    fun encodeFunctionCall(
        function: AbiFunction,
        fieldValues: List<FunctionFieldState>
    ): String {
        val inputs = JSONArray()

        function.inputs.forEachIndexed { index, abiInput ->
            val value = fieldValues.getOrNull(index)?.value.orEmpty()

            inputs.put(
                JSONObject().apply {
                    put("name", abiInput.name)
                    put("type", abiInput.type)
                    put("value", value)
                }
            )
        }

        return JSONObject().apply {
            put("function", AbiParser.buildSignature(function))
            put("inputs", inputs)
        }.toString()
    }
}