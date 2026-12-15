# Teléfono KDF LuX

Aplicación de telefonía Android nativa en Kotlin/Jetpack Compose. El código incluye interfaz de marcador, contactos, registro de llamadas, modelos de telefonía, detección SIM, seguridad criptográfica local, audio/háptica y pantallas de información técnica.

## Requisitos
- Android Studio, JDK 17 y Android SDK Platform 36.
- Android 7.0 (API 24) o superior.
- Para validar funciones de telefonía, usa un teléfono físico con SIM; un emulador no reproduce todas las capacidades del operador.

## Compilación
El repositorio contiene propiedades del Gradle Wrapper, pero no se encontró `gradlew` ni `gradle-wrapper.jar`. Abre el proyecto en Android Studio para sincronizarlo/regenerar el wrapper o instala Gradle compatible y ejecuta:
```bash
gradle clean assembleDebug
gradle test
gradle lint
``
APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Permisos y límites Android
La app declara permisos sensibles de llamadas, contactos, registro y micrófono. Android y Google Play restringen el acceso a SMS/registro de llamadas y a funciones de telefonía según versión, rol predeterminado, región y política. Solicita permisos en tiempo de ejecución, explica su finalidad y no asumas que el permiso declarado concede acceso. Las funciones del operador/SIM dependen del dispositivo y la red.

## Firma Release
Configura un keystore propio mediante `KEYSTORE_PATH`, `STORE_PASSWORD` y `KEY_PASSWORD`. No publiques secretos ni reemplaces el certificado de una app ya instalada.

## Validación funcional
Prueba llamadas, contactos, registro, detección SIM, audio y permisos en hardware compatible. Las clases presentes en el repositorio son inventario de código, no prueba de que el operador habilite cada función.
