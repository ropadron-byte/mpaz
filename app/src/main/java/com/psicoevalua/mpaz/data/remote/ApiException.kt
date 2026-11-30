package com.psicoevalua.mpaz.data.remote

import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.HttpException
import java.io.IOException

/**
 * Error uniforme de la API. `codigo` es el valor del campo JSON `codigo`
 * (CODIGO_INVALIDO, CODIGO_VENCIDO, CODIGO_USADO, REGLA_NEGOCIO, …).
 * `http == 0` significa que no hubo conexión.
 */
class ApiException(
    val http: Int,
    val codigo: String?,
    override val message: String
) : Exception(message)

/** Añade el token que corresponde según la ruta: alumno para /estudiante, psicólogo para el resto. */
class AuthInterceptor(
    private val tokenDeRuta: (String) -> String?
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val peticion = chain.request()
        val token = tokenDeRuta(peticion.url.encodedPath)
        val conToken = if (token.isNullOrBlank()) peticion
        else peticion.newBuilder().header("Authorization", "Bearer $token").build()
        return chain.proceed(conToken)
    }
}

private val jsonErrores = Json { ignoreUnknownKeys = true; explicitNulls = false }

/** Convierte una respuesta HTTP de error o un fallo de red en [ApiException]. */
fun errorApi(e: Throwable): ApiException = when (e) {
    is ApiException -> e
    is HttpException -> {
        val cuerpo = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        val dto = cuerpo?.let {
            runCatching { jsonErrores.decodeFromString<ErrorDto>(it) }.getOrNull()
        }
        ApiException(
            http = e.code(),
            codigo = dto?.codigo,
            message = dto?.mensaje ?: dto?.error ?: mensajePorHttp(e.code())
        )
    }
    is IOException -> ApiException(
        http = 0,
        codigo = "SIN_CONEXION",
        message = "No se pudo conectar con el servidor. Revisa tu conexión a Internet."
    )
    else -> ApiException(
        http = 0,
        codigo = "ERROR_INESPERADO",
        message = e.message ?: "Ocurrió un error inesperado."
    )
}

private fun mensajePorHttp(code: Int): String = when (code) {
    400 -> "Los datos enviados no son válidos."
    401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
    403 -> "No tienes permiso para realizar esta acción."
    404 -> "No encontramos la información solicitada."
    409 -> "La acción no se puede realizar en este estado."
    410 -> "El código ya venció."
    else -> "El servidor respondió con un error ($code)."
}
