package com.firstplay.app.data.model

import com.google.gson.annotations.SerializedName
import com.google.gson.annotations.JsonAdapter
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonWriter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken

class FlexibleStringAdapter : TypeAdapter<String>() {
    override fun write(out: JsonWriter, value: String?) {
        out.value(value)
    }

    override fun read(input: JsonReader): String {
        val token = input.peek()
        return when (token) {
            JsonToken.STRING -> input.nextString()
            JsonToken.NUMBER -> input.nextString()
            JsonToken.BOOLEAN -> input.nextBoolean().toString()
            JsonToken.BEGIN_ARRAY -> {
                val list = mutableListOf<String>()
                input.beginArray()
                while (input.hasNext()) {
                    val currentToken = input.peek()
                    if (currentToken == JsonToken.STRING || currentToken == JsonToken.NUMBER) {
                        list.add(input.nextString())
                    } else {
                        input.skipValue()
                    }
                }
                input.endArray()
                list.joinToString(", ")
            }
            JsonToken.NULL -> {
                input.nextNull()
                ""
            }
            else -> {
                input.skipValue()
                ""
            }
        }
    }
}

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

data class AuthData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: User
)

data class User(
    @SerializedName("id_user") val idUser: String = "",
    val nama: String = "",
    val email: String = "",
    @SerializedName("no_telepon") val noTelepon: String = "",
    val role: String = "CUSTOMER",
    @SerializedName("status_akun") val statusAkun: String = "AKTIF",
    val metadata: Map<String, Any?> = emptyMap(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

