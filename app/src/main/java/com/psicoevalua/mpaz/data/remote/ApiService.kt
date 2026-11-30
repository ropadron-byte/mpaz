package com.psicoevalua.mpaz.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Contrato REST del backend MPAZ PsicoEvalúa. */
interface ApiService {

    // Autenticación
    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("api/v1/auth/perfil")
    suspend fun perfil(): UsuarioDto

    @POST("api/v1/auth/logout")
    suspend fun logout()

    // Instrumentos
    @GET("api/v1/psicologo/instrumentos")
    suspend fun instrumentos(): List<InstrumentoResumenDto>

    @GET("api/v1/psicologo/instrumentos/{id}")
    suspend fun instrumento(@Path("id") id: Long): InstrumentoDetalleDto

    @POST("api/v1/psicologo/instrumentos")
    suspend fun crearInstrumento(@Body body: InstrumentoRequest): InstrumentoDetalleDto

    @PUT("api/v1/psicologo/instrumentos/{id}")
    suspend fun editarInstrumento(
        @Path("id") id: Long,
        @Body body: InstrumentoRequest
    ): InstrumentoDetalleDto

    // Estudiantes
    @GET("api/v1/psicologo/estudiantes")
    suspend fun estudiantes(): List<EstudianteDto>

    // Aplicaciones
    @GET("api/v1/psicologo/aplicaciones")
    suspend fun aplicaciones(
        @Query("pagina") pagina: Int = 0,
        @Query("tamanio") tamanio: Int = 100
    ): PaginaAplicacionesDto

    @POST("api/v1/psicologo/aplicaciones")
    suspend fun crearAplicacion(@Body body: CrearAplicacionRequest): AplicacionCreadaDto

    @POST("api/v1/psicologo/aplicaciones/{id}/codigo")
    suspend fun renovarCodigo(@Path("id") id: Long): AplicacionCreadaDto

    @GET("api/v1/psicologo/aplicaciones/{id}")
    suspend fun aplicacion(@Path("id") id: Long): RevisionDto

    @POST("api/v1/psicologo/aplicaciones/{id}/revisar")
    suspend fun revisar(@Path("id") id: Long): RevisionDto

    @POST("api/v1/psicologo/aplicaciones/{id}/observaciones")
    suspend fun observacion(
        @Path("id") id: Long,
        @Body body: ObservacionRequest
    ): ObservacionDto

    // Auditoría
    @GET("api/v1/psicologo/auditoria")
    suspend fun auditoria(
        @Query("pagina") pagina: Int = 0,
        @Query("tamanio") tamanio: Int = 50
    ): PaginaAuditoriaDto

    // Estudiante
    @POST("api/v1/estudiante/acceso")
    suspend fun acceso(@Body body: AccesoRequest): AccesoResponseDto

    @GET("api/v1/estudiante/actividad")
    suspend fun actividad(): ActividadDto

    @POST("api/v1/estudiante/actividad/iniciar")
    suspend fun iniciarActividad(): ActividadDto

    @POST("api/v1/estudiante/actividad/respuestas")
    suspend fun responder(@Body body: RespuestaRequest): RespuestaDto

    @POST("api/v1/estudiante/actividad/finalizar")
    suspend fun finalizarActividad(): FinalizacionDto
}
