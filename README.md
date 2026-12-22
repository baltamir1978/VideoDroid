<p align="center"><img src="docs/icono.png" width="96" alt="Icono de LinVideo"></p>

<h1 align="center">LinVideo</h1>

<p align="center"><b>Descarga vídeo y audio de YouTube y de cientos de webs, y busca en 19 a la vez</b></p>

<p align="center"><img alt="versión: 0.2.4" src="https://img.shields.io/badge/versi%C3%B3n-0.2.4-2E7D32"> <img alt="Android: 12+ arm64" src="https://img.shields.io/badge/Android-12%2B%20arm64-3DDC84?logo=android&logoColor=white"> <img alt="yt--dlp: FFmpeg" src="https://img.shields.io/badge/yt----dlp-FFmpeg-FF0000"> <img alt="Kotlin: Compose" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white"></p>

<p align="center">
  <img src="docs/capturas/linvideo-descargar.webp" width="220" alt="Descargar un enlace">
  <img src="docs/capturas/linvideo-buscar.webp" width="220" alt="Buscar en YouTube">
</p>

Es la versión para Android de [LinVideo](https://github.com/baltamir1978/LinVideo), la app de Linux, con yt-dlp y FFmpeg dentro de la app. No es un port línea a línea: se escribe en Kotlin con LinVideo como especificación, con los mismos comportamientos y textos (el plan está en `LinVideo-Android.md`). Va como APK suelto, fuera de Google Play.

## Descargar

El APK firmado de la última versión está en **[Releases](../../releases/latest)**: se descarga y se abre en el móvil.

## Qué hace

- **Cinco modalidades**: vídeo a la máxima calidad, vídeo compatible (H.264 + AAC), MP3 con
  etiquetas y portada, audio original y **GIF** con paleta propia.
- Techo de resolución, **recorte** por tiempo y **«Formatos…»** para elegir a mano lo que ofrece
  la web.
- **Cola** con descargas simultáneas, en segundo plano con una notificación del lote y «Cancelar
  todo». Reintentar, abrir, compartir y ver el registro de cada una.
- Si la app se cierra a medias, al volver ofrece **recuperar** lo pendiente, con una casilla por
  descarga. Lo que se cancela se reanuda donde se quedó.
- **Compartir → LinVideo** desde cualquier app, y enlaces `linvideo:https://…`. Entra en la cola
  con el tipo por defecto, y desde la notificación se puede cambiar. Un enlace `linvideo:` (que
  puede venir de cualquier página web) pregunta antes de descargar.
- Aviso al volver a la app con un **enlace copiado**.
- **Buscador**: YouTube, Dailymotion, PeerTube, Archive.org, Reddit, SoundCloud, Mixcloud y doce
  webs para adultos. Una web, una categoría o todas, con los resultados mezclados por rondas.
  Miniaturas, duración, visitas y **vista previa** sin descargar.
- **Afinar** los resultados: `"frase exacta"`, `-palabra` para excluir, «Todas las palabras» (en
  el título o el autor), duración corta / media / larga y orden por visitas o duración. Se
  aplica en el móvil a lo ya cargado, así que funciona igual en todas las webs.
- Nombres de archivo limpios (sin identificador, emojis, «Official Video»…), metadatos,
  subtítulos, límite de velocidad, `cookies.txt` y opciones extra de yt-dlp.
- yt-dlp se **actualiza solo** una vez al día, o a mano desde Ajustes.
- **Modo escritorio** (pantallas grandes, ventanas y plegables): riel de navegación y contenido centrado, sin recrearse al cambiar el tamaño de la ventana.
- Guarda en `Download/LinVideo` (o la subcarpeta que se elija), sin pedir permisos, y los archivos
  aparecen en la galería y en la app de música.

## Compatible con Jarvis

La app tiene una puerta para [Jarvis](https://github.com/baltamir1978/droid-common) (un asistente personal): desde él se puede buscar vídeos, descargarlos (vídeo o sólo audio), ver cómo van las descargas y cancelarlas. Es un proveedor de contenido (`JarvisDoor`, sobre `JarvisLink` de droid-common) que sólo contesta a la app del asistente, comprobando su firma; sin ella instalada no hace nada.

## Compilar

Android 12 o posterior, arm64. Con el JDK 17 y el SDK 37 (AGP 9.5, Gradle 9.9, Kotlin 2.4; la
interfaz usa material3 1.5, que pide compileSdk 37):

```sh
./gradlew testDebugUnitTest lintDebug assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

**Edición «sólo YouTube» (YouAudio)**: `./gradlew assembleRelease -Pedicion=youtube`. Es la
misma app, pero sólo busca en YouTube y sólo acepta enlaces de YouTube. Lleva otro paquete
(`es.altamirano.youaudio`) y guarda en `Download/YouAudio`, así que se puede instalar junto a LinVideo.

La release se firma con una clave que vive fuera del repositorio (ver `CLAUDE.md`); sin ella sale
sin firmar. En cada push, GitHub Actions pasa las pruebas y el lint
(`.github/workflows/android.yml`). `Tools/probar-ytdlp.sh` prueba los argumentos de yt-dlp en el ordenador, sin móvil.

## Aviso

Pensada para uso personal. Quien la usa es responsable de lo que descarga: los derechos de autor y
las condiciones de cada web siguen valiendo. Las webs para adultos, sólo para mayores de edad. Sin
afiliación con ninguna de las webs a las que se conecta. El texto completo sale al abrir la app
por primera vez.

## Licencia

Usa [youtubedl-android](https://github.com/yausername/youtubedl-android) (GPL-3.0), que trae yt-dlp,
Python, FFmpeg y QuickJS.
