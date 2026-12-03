package com.xuper.tvpc

/**
 * Sin bloqueo de actualización: este build NUNCA fuerza OTA.
 * No hay checkUpdate ni DialogManager de update.
 * Si en el futuro agregas version.json, consulta este flag primero.
 */
object UpdateBlocker {
  const val DISABLED = true
  fun shouldCheck(): Boolean = !DISABLED
  fun version(): String = "3.1.100-noupdate"
}
