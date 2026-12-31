# Pixelbox Lite

Aplicación Android nativa desarrollada con Kotlin y Jetpack Compose. No usa WebView ni requiere cuenta.

## Estado del desarrollo

La aplicación ya tiene navegación por categorías, búsqueda y favoritos persistentes en el dispositivo. Las herramientas funcionales se ejecutan localmente y no envían el contenido a servidores.

### Herramientas implementadas

- Cronómetro con inicio, pausa y reinicio.
- Conversor de longitud, masa, temperatura y volumen.
- Analizador de texto: caracteres, palabras, líneas y oraciones.
- Conversor numérico entre bases 2, 8, 10 y 16.
- Calculadora con operaciones, paréntesis, potencias, trigonometría en grados, raíz cuadrada y logaritmos.
- Formateador y validador JSON.
- Inspector de color HEX, RGB y HSL.
- Huella SHA-256 de texto.
- Codificador y decodificador Base64.
- Codificador y decodificador de componentes URL.

Las herramientas que todavía no tienen implementación real se mantienen identificadas como pendientes y no se presentan como terminadas.

## Construcción

- Android nativo: Kotlin + Jetpack Compose.
- JDK 17.
- Android SDK 35.
- Min SDK 23.
- Compilación de depuración: `gradle :app:assembleDebug`.

El flujo de GitHub Actions está configurado para ejecución manual durante el desarrollo. No se generan APK automáticamente con cada cambio.