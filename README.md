# XuperTV-Android — esqueleto nativo (Kotlin + Media3)

Base para migrar la idea de XuperTV-PC v1.1.0 a APK sin arrastrar el backend Node.

> No incluye ni claves ni hosts del portal actual. Conecta aquí tu CMS legal,
> tu lista M3U propia o fuentes públicas (ej. tu `ar_lista.m3u` local).

## Estructura

```
XuperTV-Android/
  settings.gradle
  build.gradle
  app/build.gradle
  app/src/main/AndroidManifest.xml
  app/src/main/java/com/xuper/tvpc/MainActivity.kt
  app/src/main/java/com/xuper/tvpc/portal/PortalClient.kt
  app/src/main/java/com/xuper/tvpc/portal/CatalogModels.kt
  app/src/main/java/com/xuper/tvpc/player/PlayerManager.kt
  app/src/main/java/com/xuper/tvpc/ui/HomeScreen.kt
  app/src/main/java/com/xuper/tvpc/ui/DetailScreen.kt
```

## Compilar

1. Abrir en Android Studio Flamingo+.
2. `Sync Gradle` (usa `media3 1.4.1`, `retrofit 2.11`, `compose BOM 2024.06`).
3. Edita `PortalClient.kt` → `BASE_URL` a tu backend.
4. Run en móvil o Android TV (D-pad listo en `HomeScreen`).

## Qué portar desde PC v1.1.0

- `service/live-fallback.js` → `PortalClient.getLiveChannels()` con mismo fallback local.
- `service/moviezone.js (lamovie)` → solo si tienes derechos; si no, usa tu CMS.
- `desktop-dlna.js` → `PlayerManager.cast()` con MediaRouter.
- `ui/js/desktop-controls.js` → atajos `F11/±10s/velocidad` ya mapeados en `PlayerManager`.

Ver `portal/PortalClient.kt` para el contrato exacto.
