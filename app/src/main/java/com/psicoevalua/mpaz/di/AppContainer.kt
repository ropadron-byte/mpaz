package com.psicoevalua.mpaz.di

import android.content.Context
import com.psicoevalua.mpaz.BuildConfig
import com.psicoevalua.mpaz.core.CodigoGenerator
import com.psicoevalua.mpaz.data.RepositorioEstudiante
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.remote.ApiService
import com.psicoevalua.mpaz.data.remote.AuthInterceptor
import com.psicoevalua.mpaz.data.remote.RepositorioRemoto
import com.psicoevalua.mpaz.data.session.SessionManager
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Dependencias de la app: un solo [RepositorioRemoto] expuesto con las dos interfaces.
 * Las lecturas se cachean en `StateFlow`; las escrituras van a la API de Railway.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val sessionManager = SessionManager(appContext)
    val codigoGenerator = CodigoGenerator()

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        coerceInputValues = true
    }

    private val cliente: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(sessionManager::tokenParaRuta))
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }
        )
        .build()

    private val api: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(cliente)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ApiService::class.java)

    private val repositorio = RepositorioRemoto(api, sessionManager)

    val repositorioPsicologo: RepositorioPsicologo = repositorio
    val repositorioEstudiante: RepositorioEstudiante = repositorio
}
