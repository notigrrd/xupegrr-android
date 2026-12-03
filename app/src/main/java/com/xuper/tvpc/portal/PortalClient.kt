package com.xuper.tvpc.portal

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Contrato genérico. Apunta a TU backend legal.
 *
 * En PC v1.1.0 esto era http://127.0.0.1:8915/{home,search,detail,resolve,resolveLive}.
 * Aquí lo haces HTTPS contra tu servidor, sin Node embebido.
 *
 * NO pongas aquí hosts/keys del port actual. Pon tu CMS:
 *   BASE_URL = "https://mi-cms-propio.example.com/"
 */
interface PortalApi {
  @GET("home") suspend fun home(@Query("root") root: String): Map<String, List<Title>>
  @GET("search") suspend fun search(@Query("q") q: String): List<Title>
  @GET("detail") suspend fun detail(@Query("id") id: String): Map<String, Any>
  @GET("resolve") suspend fun resolve(@Query("id") id: String): Map<String, String>
  @GET("liveChannels") suspend fun liveChannels(): List<Channel>
}

object PortalDefaults {
  const val BASE_URL = "https://REEMPLAZAR-POR-TU-BACKEND/"
  const val CONNECT_TIMEOUT_S = 8L
}
