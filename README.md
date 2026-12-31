# Pixelbox Lite

Catálogo actual: 292 herramientas nativas, cada una con un icono pixel-art propio.

Aplicación Android nativa en Kotlin + Jetpack Compose. La interfaz no es una web empaquetada; el visor HTML es una herramienta aislada para ejecutar proyectos locales. No requiere cuenta.

## Herramientas implementadas


### Special
### Editor de vídeo (en desarrollo)
- Nueva entrada nativa «Editor de vídeo» integrada en la categoría Special.
- Base de interfaz oscura inspirada en editores móviles de línea de tiempo: previsualización, lista horizontal de clips, selección de clip y controles de recorte de inicio/final.
- Importación de varios vídeos mediante el selector de Android, reproducción local con Media3 y exportación MP4 del clip seleccionado con recorte aplicado.
- La exportación inicial procesa un clip por operación; la composición multipista, música, títulos, filtros, transiciones, keyframes, velocidad y controles avanzados todavía no están implementados. No se presenta esta base como una réplica completa de VN.
- Sin funciones de IA.

- Calculadora científica, accesible desde la categoría Special.
- Editor de audio local: importa WAV y formatos compatibles con el decodificador multimedia de Android; recorta, divide, une o mezcla pistas superpuestas, ajusta volumen, normaliza, aplica fundidos, invierte, cambia velocidad, añade eco, aplica filtros pasa bajos/pasa altos, reproduce una vista previa y exporta WAV PCM de 16 bits. La edición se limita para proteger la memoria del dispositivo.
- Traductor con descarga bajo demanda de modelos de español, inglés y portugués. Los paquetes descargados permiten traducir sin conexión. English (UK) se ofrece como perfil separado de interfaz y aplica ajustes comunes de ortografía británica sobre el modelo inglés compartido; no es un modelo regional independiente.

### Matemáticas y ciencia
- Calculadora científica con variables, paréntesis, potencias, trigonometría en grados, raíces y logaritmos.
- Conversor de bases 2, 8, 10 y 16.
- Porcentajes, razones, fracciones, números romanos y factorización prima.
- Solucionador de ecuaciones cuadráticas con resultados complejos.
- Geometría de círculos, rectángulos y triángulos.
- Estadística descriptiva: media, mediana, extremos y desviación estándar.
- Aritmética compleja, vectores 3D, matrices 2×2 y 3×3, graficador de funciones, MCD/MCM, sistemas lineales y polinomios.
- Logaritmos, triángulos trigonométricos, progresiones, combinatoria, potencias modulares, criba de primos, matrices inversas y geometría analítica 2D/3D.
- Ley de Ohm, densidad, movimiento, energía cinética, presión, fuerza, trabajo, potencia, momento, ondas, calor específico, óptica, resistencias, empuje y ley de Hooke.
- Factoriales y sucesión de Fibonacci.
- Derivadas numéricas e integrales aproximadas por Simpson.
- Cuenta regresiva, Pomodoro, diferencia y suma de fechas, marcas de tiempo Unix y estimador de transferencia.
- Conversor de longitud, área, masa, temperatura, volumen, velocidad y tiempo.

### Texto y desarrollo
- Analizador de texto, cambio de mayúsculas/minúsculas, inversión y frecuencia de palabras.
- Formateador y validador JSON.
- Codificador/decodificador Base64, hexadecimal y URL.
- Traductor Morse, cifrado César y binario/UTF-8.
- Cifrado autenticado AES-GCM con derivación de clave PBKDF2.
- Decodificador de encabezado y payload JWT (sin verificación de firma).
- Checksums CRC32 y hashes SHA-256/SHA-512.
- UUID, números aleatorios, generador de slug, orden y deduplicación de líneas, frecuencia de caracteres y probador de expresiones regulares.
- Entidades HTML, análisis de URL, constructor de parámetros, Unicode y minificación JSON.
- Minificador JSON, comprobador de contraste WCAG, conversor de tamaño de archivo y relación de aspecto.
- Generador de paletas, conversores RGB/CMYK y HSL/HEX, mezclador de colores, CSS gradient, box-shadow y border-radius.
- Comparador, ordenamiento, limpieza y numeración de líneas, análisis de frecuencia y unicidad de palabras, conversores de casos y detector de palíndromos.
- Calculadora IPv4/CIDR, conversor CSV a JSON, formateador MAC, análisis de rangos de puertos, ancho de banda y URL.
- Ángulos, Pitágoras, primalidad, divisores, aritmética binaria y calendario.
- Formateador SQL, HMAC-SHA256, Base32, JSON Path, Markdown, Unicode, analizador de query URL y generadores CSS Flexbox/Grid/Transform/transition/media query.
- Generador de contraseñas con SecureRandom.
- Editor HTML/CSS/JavaScript con vista previa local y solicitudes de red bloqueadas.
- Editor/validador SVG con vista previa local y vectorización monocroma de imágenes a SVG.
- Editor de imágenes con rotación, escala de grises, inversión de colores, redimensionamiento y exportación PNG.
- Generador de huellas SHA-256 para texto y archivos.

### Archivos, imágenes y multimedia
- Explorador de carpetas con acceso limitado al directorio seleccionado.
- Gestor ZIP, listado de contenido, Base64 de archivos, lector de texto, análisis de metadatos, firmas y tamaños.
- Lector de códigos QR desde imágenes, conversor Data URI, validador XML y compresor GZIP.
- Visor PDF sin conexión con navegación por páginas.
- Herramientas de imagen: metadatos, pixelado, volteo, recorte, eliminación de fondos uniformes, rotación, escala de grises, inversión y redimensionamiento.
- Dibujo multicapa con visibilidad, deshacer y exportación PNG.
- Reproductores de audio y vídeo locales, más lectura de metadatos multimedia y PDF.
- Bloc de notas con guardado mediante el selector de documentos de Android.
- Generador de códigos QR sin conexión.

### Sistema y personalización
- Diagnóstico de conectividad de Android.
- Favoritos persistentes, búsqueda por nombre/categoría/etiquetas.
- Ajuste de tamaño de texto y paletas predefinidas o HEX personalizadas.
- Carpeta de datos elegida por el usuario para guardar notas y algunas exportaciones de imagen, exportación/importación de ajustes, diagnóstico del dispositivo y borrado confirmado de favoritos y configuración.
- Importación y exportación de configuración.
- Diagnóstico del dispositivo y restablecimiento de ajustes/favoritos.

Las herramientas se procesan localmente siempre que la función lo permite. Los documentos guardados mediante el selector de Android permanecen en la ubicación elegida por el usuario.

## Arquitectura

- Kotlin + Jetpack Compose.
- Min SDK 23.
- Android SDK 35 / JDK 17.
- Sin registro de usuario.
- Permisos mínimos: estado de red; los archivos se eligen mediante el selector del sistema.
- GitHub Actions manual para evitar compilar APK en cada commit de desarrollo.

## Pruebas y compilación

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

El APK se compilará al terminar el desarrollo y revisar las pruebas.
- Máscara personalizada con dibujo libre sobre la vista previa, fotogramas clave representados por rombos y navegación por el tiempo del clip. Cada rombo guarda la forma dibujada en ese instante; al desplazarse entre dos rombos con igual cantidad de puntos, se interpola la posición de los puntos para animar la forma. Es una previsualización de edición: todavía no se aplica al vídeo exportado ni se guarda como proyecto persistente.

## Pixelbox Studio: editor de vídeo

El editor de vídeo nativo incluye una línea de tiempo multipista, importación de varios clips, división y duplicación no destructiva, reordenamiento, recorte por clip, control de velocidad, filtros, rotación, zoom, recorte de imagen y fundidos.

También permite superponer texto e imágenes con posición, tamaño, opacidad, tipografía y rotación animables mediante fotogramas clave; máscaras dibujadas a mano, rectangulares y elípticas; pistas de audio externas, grabación de voz local, recorte, volumen, silencio y fundidos.

Los proyectos se guardan localmente y se auto-guardan periódicamente. La exportación se realiza en el dispositivo mediante Media3 Transformer.

**Limitación actual de máscaras:** las formas se exportan como una capa visual semitransparente; todavía no funcionan como recortes alfa que oculten o revelen partes del vídeo.
