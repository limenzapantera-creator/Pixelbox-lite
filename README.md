# Pixelbox Lite

Aplicación Android nativa en Kotlin + Jetpack Compose. No es una web empaquetada, no utiliza WebView para su interfaz y no requiere cuenta.

## Funciones implementadas

Todas estas herramientas se procesan localmente:

- Cronómetro con inicio, pausa y reinicio.
- Conversor de longitud, área, masa, temperatura, volumen, velocidad y tiempo.
- Analizador de texto: caracteres, palabras, líneas y oraciones.
- Conversor entre bases numéricas 2, 8, 10 y 16.
- Calculadora de porcentajes y aumentos/disminuciones.
- Simplificador de razones enteras.
- Conversor de números romanos y decimales.
- Descomposición de números en factores primos.
- Herramientas de texto: mayúsculas/minúsculas, inversión de texto y frecuencia de palabras.
- Calculadora con paréntesis, potencias, trigonometría en grados, raíz cuadrada, logaritmos, pi y e.
- Formateador y validador JSON.
- Inspector de color HEX, RGB y HSL.
- Huella SHA-256 para texto y archivos.
- Codificador y decodificador Base64.
- Codificador y decodificador URL.
- Bloc de notas con guardado mediante el selector de documentos de Android.
- Visor PDF sin conexión con navegación por páginas.
- Generador de códigos QR sin conexión.

La aplicación incluye búsqueda, categorías y favoritos persistentes. Se agregaron pruebas unitarias para operaciones matemáticas, conversión de unidades y utilidades numéricas. Los módulos todavía no implementados no se anuncian como funcionales.

## Arquitectura y compatibilidad

- Kotlin + Jetpack Compose.
- Min SDK 23.
- Android SDK 35 / JDK 17.
- Sin registro ni envío de documentos a servidores.
- Acceso a archivos mediante selectores del sistema, solicitando acceso solo cuando se utiliza la función.
- GitHub Actions manual para evitar compilar APK en cada commit de desarrollo.

## Compilar y probar

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

El APK final se generará cuando termine el desarrollo y se hayan revisado las pruebas y la compilación.