# ProAudioRackUltra

Proyecto Android nativo para Android Studio, orientado a Infinix HOT 40 Pro / Android 13.

## Abrir y compilar
1. Extrae el ZIP.
2. Abre la carpeta `ProAudioRackUltra` desde Android Studio.
3. Usa JDK 17 y deja que Gradle sincronice.
4. Ejecuta la configuración `app` en un dispositivo o emulador.
5. Para APK local: `gradle assembleDebug` (requiere Gradle 8.7 y Android SDK 35).

También puedes subir el proyecto a GitHub y ejecutar el workflow `Build ProAudioRackUltra APK`. El APK aparece como Artifact al terminar correctamente.

## Qué incluye
- Interfaz Jetpack Compose con 10 skins.
- Controles táctiles de rack, bypass y bloqueo visual.
- Módulos UI de subarmónicos, contour/proceso, limitador, EQ y telemetría.
- Núcleo DSP PCM estéreo (`RackDsp`) con síntesis subarmónica básica, contour de graves, realce HF conservador, filtro subsónico y soft limiter.
- Configuración arm64-v8a, permisos declarados, recursos XML, ProGuard y CI.

## Límites funcionales importantes
El núcleo DSP procesa buffers PCM Float estéreo que la propia aplicación le entregue. Android no ofrece a una app normal un punto de inserción universal para modificar el audio de Spotify, YouTube u otras apps. Para procesar audio externo se requiere una ruta de reproducción/captura propia o una arquitectura compatible (por ejemplo, Audio Playback Capture con consentimiento y reproducción en la app). Los medidores de esta primera entrega son demostrativos; no representan mediciones reales de una ruta de audio activa.

La emulación es inspirada en principios generales de restauración de subarmónicos y contour multibanda. No es una reproducción exacta del circuito, curvas o comportamiento propietario de AudioControl The Epicenter ni BBE 882i. Ajustar siempre con volumen bajo y protección adecuada para los altavoces/subwoofers.

## Firma
Se incluye `app/debug.keystore` para mantener la identidad de firma debug entre compilaciones de este proyecto. No publiques este archivo ni compartas su contraseña. Para una app de producción, genera y custodia una llave release privada distinta.
