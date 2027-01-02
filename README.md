# Registro de ocio

App de Android para llevar el registro de tu ocio: videojuegos,
películas y series, cada uno con su carátula, plataforma o dónde lo
viste, género, etiquetas, reseña, nota de 0 a 10 con décimas (8,2),
si lo recomiendas y sus estados con etiqueta de color —puedes poner
varios a la vez, como Terminado + Platinado— (amarillo «Lo tengo»,
verde «Terminado»/«Vista», azul «Platinado» solo en juegos, naranja
«Suscripción» con su servicio, blanco «Sin empezar»/«Sin ver», rojo
«A medias»/«En curso» y rosa «Deseado») y la fecha en que lo terminaste o la viste,
si quieres ponerla.

Galería de miniaturas con color Material 3 Expressive: color dinámico
del sistema (el de tu fondo de pantalla, claro u oscuro según el
móvil; en Android anterior a 12, un esquema expresivo propio de
reserva) repartido por tarjetas, buscador, barra inferior y detalle;
las etiquetas de estado conservan siempre sus colores. Menú inferior
flotante de tres pestañas solo con iconos, que se animan al cambiar de
sección, con vibración háptica sutil al cambiar y al seleccionar, y el
**+** de añadir en un círculo separado al lado de la píldora: **Buscar**
(búsqueda completa con filtros por plataforma, género, etiqueta,
estado, tipo, recomendación y nota mínima; la foto minimalista de todo
el ocio se exporta desde el menú ⋮ → Exportar galería), **Biblioteca** (icono de libros; agrupados por plataforma, género o
tipo, o listado plano de todo por orden alfabético con cabeceras de
letra; arriba, en una sola fila, dos píldoras compactas de iconos:
a la izquierda el agrupador y a la derecha la visualización
—Grande, Pequeña, Lista y Compacta—, que se recuerdan entre
aperturas) y **Calendario** (calendario mensual, de lunes a domingo,
con los días en que terminaste cada registro marcados; al tocar un
día ves los registros de ese día, y al final quedan los terminados,
vistas o platinados sin fecha para ponérsela). La fecha se pone
editando el registro, con un selector de fecha, y se puede quitar;
nunca se rellena sola. El detalle de cada registro es una ficha
compacta con la carátula a un lado y, si tiene fecha, cuándo lo
terminaste o la viste.

Es una app nativa en Kotlin con Jetpack Compose. Los datos viven solo en
tu móvil: no hay cuentas ni servidor. Las carátulas se buscan por el
título en Steam y GOG (videojuegos); para películas y series se
prueba en varias fuentes sin clave (Apple/iTunes en varios países,
TVMaze en series y Wikipedia, que resuelve el título en español a
la obra original), con variantes del título y las candidatas
ordenadas por parecido y con su año, o puedes subir una foto tuya.
Si ningún resultado se parece al título, no se enseñan carátulas sin
relación: el aviso recuerda el tipo elegido (siempre visible arriba
del editor) por si hay que cambiarlo y volver a buscar.

## Cómo se actualiza

La app se actualiza desde los *Releases* de este repo de GitHub:

1. Al abrirla, y también desde el menú **⋮ → Buscar actualización**,
   comprueba si hay una versión más nueva publicada aquí.
2. Si la hay, te avisa, descarga el APK y Android te pide confirmar la
   instalación. Ese toque de confirmación es obligatorio fuera de
   Play Store; ninguna app puede instalarse sola en silencio.
3. Tus registros y carátulas se conservan al actualizar.

Publicar una versión nueva es subir el código a `main` con la versión
subida en `app/build.gradle.kts` (`versionName` y `versionCode`).
GitHub Actions compila el APK firmado y crea el release solo. Si la
versión no cambia, no se publica nada.

## El único paso manual: la contraseña de firma

Todas las versiones deben ir firmadas con la misma clave, o Android no
dejará actualizar encima de la anterior. La clave se genera sola la
primera vez y queda guardada en este repo en
`signing/keystore.p12.b64`, pero **cifrada**: solo se abre con una
contraseña que no está en el repo, sino en un secreto de GitHub que
tienes que crear tú una única vez:

1. En este repo, entra en **Settings → Secrets and variables → Actions**.
2. Pulsa **New repository secret**.
3. Nombre: `KEYSTORE_PASSWORD`
4. Valor: una contraseña fuerte que inventes tú.
5. **Guárdala en tu gestor de contraseñas.** Si la pierdes, no se podrá
   firmar ninguna actualización más y tocaría desinstalar la app para
   instalar otra, perdiendo los datos que no hayas exportado.

La contraseña no debe escribirse nunca en el código ni en ningún
archivo del repo. El archivo `signing/keystore.p12.b64` sí debe quedarse
en el repo: sin él, la siguiente compilación generaría otra clave
distinta y las actualizaciones dejarían de funcionar.

## Bloqueo con huella

En el menú **⋮ → Bloqueo con huella** puedes proteger la app: al
abrirla, y al volver tras un rato en segundo plano, pedirá tu huella
o el PIN, patrón o contraseña del móvil. Volver de un selector del
sistema (una foto, la copia de seguridad) no la pide a cada momento.
Viene desactivado; activarlo y desactivarlo también pide huella o PIN
para confirmar. Si el móvil no tiene huella ni PIN configurados, no
deja activarlo, para que no te quedes fuera.

## Copia de seguridad

En el menú **⋮** de la app:

- **Exportar copia de seguridad**: guarda un archivo JSON con todos tus
  registros y las carátulas dentro. Guárdalo donde quieras (Drive, tu PC…).
- **Importar copia de seguridad**: lee ese archivo y sustituye el
  registro actual por el de la copia. Pide confirmación antes.

Haz una copia antes de cambiar de móvil: los datos no se sincronizan
con ningún sitio.

## Compilar en local

Necesitas JDK 17, el SDK de Android (plataforma 35) y Gradle 8.9 o
superior. El repo no incluye el *wrapper* de Gradle a propósito, para
que todos los archivos sean texto; Android Studio puede abrir el
proyecto y compilarlo igualmente.

```bash
# Versión de pruebas (se instala junto a la buena, con sufijo .debug)
gradle assembleDebug

# Versión firmada, pasando tu clave por variables de entorno
KEYSTORE_PATH=/ruta/a/tu/keystore.p12 \
KEYSTORE_PASSWORD='tu-contraseña' \
KEY_ALIAS=registro \
gradle assembleRelease
```

Sin esas variables, `assembleRelease` compila con firma de depuración
para poder probar, pero ese APK no sirve para actualizar la app
instalada. En GitHub Actions, si aún no existe la clave ni el secreto,
la compilación se salta con un aviso hasta que crees el secreto; una
vez creada la clave, si falta el secreto la compilación falla, para no
publicar nunca un APK mal firmado.

## Estructura

- `app/src/main/java/com/sergit22/registrovideojuegos/`
  - `MainActivity.kt` — toda la interfaz Compose (pestañas Buscar,
    Biblioteca y Calendario, detalle, editor, filtros).
  - `Game.kt` — modelo (tipo, estados con color) y listas de
    plataformas y géneros por tipo.
  - `GameStore.kt` — guardado en JSON local y copia de seguridad.
  - `Recommendations.kt` — antigua sección Recomendaciones, retirada
    en la v2.4.0; el archivo queda sin usar y los registros guardados
    con la etiqueta «Favorito» se conservan.
  - `AppLock.kt` — bloqueo opcional con huella o PIN del móvil,
    activable desde el menú ⋮.
  - `Gallery.kt` — foto minimalista de todo el ocio, exportable
    desde el menú ⋮ como PNG a la galería del móvil (MediaStore).
  - `Covers.kt` — búsqueda de carátulas en Steam/GOG, TVMaze y Apple.
  - `Updater.kt` — comprobación y descarga de actualizaciones.
- `.github/workflows/build-release.yml` — compilación y publicación
  automática del APK firmado en cada versión nueva.
