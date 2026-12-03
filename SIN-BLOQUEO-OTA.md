# APK sin bloqueo de actualización

Este proyecto **no incluye ningún check de `version.json` ni diálogo OTA**.
`UpdateBlocker.DISABLED = true` y `shouldCheck() = false`.

## Compilar sin Android Studio (nube)

1. Sube `XuperTV-Android/` a un repo GitHub.
2. Pestaña Actions → `Build debug APK (sin bloqueo OTA)` → Run.
3. Descarga el artefacto `XuperTV-noupdate-debug/*.apk` e instálalo.
   En Android TV permite `Fuentes desconocidas`.

## Compilar local (si instalas Studio)

- Android Studio Flamingo+, JDK 17, SDK 34.
- Sync Gradle → Run `app` en móvil o Android TV.
- Para release firma con tu keystore propio:
  `keytool -genkey -keystore xuper.jks -alias xuper -keyalg RSA -keysize 2048 -validity 3650`
