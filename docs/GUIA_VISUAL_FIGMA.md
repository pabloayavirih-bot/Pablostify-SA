# Guía visual de PabloStify basada en el PDF de Figma

Fuente: `SPOTIFY MOBILE APP (Community).pdf`, aportado por el usuario. Revisión visual de las páginas completas 23–56 el 6 de diciembre de 2026. Las páginas 1–22 son en su mayoría componentes aislados y material auxiliar; no se usan como base para la composición de pantallas. Esta guía describe el patrón visible y no atribuye medidas exactas de Figma a un PDF que no las especifica.

## Identidad que se debe conservar

- Fondo casi negro en Inicio, Buscar y Biblioteca; superficies oscuras ligeramente más claras para tarjetas, minirreproductor y controles.
- Texto principal blanco, texto secundario gris y acento de marca rojo `#EF394C` en PabloStify, sustituyendo el verde del modelo. No teñir de rojo las portadas ni las tarjetas de géneros: conservan sus colores propios.
- Portada cuadrada como elemento visual dominante. El logotipo de PabloStify reemplaza el símbolo original únicamente donde el diseño muestra la marca o el avatar; la portada del álbum conserva su arte.
- Jerarquía tipográfica compacta: título de pantalla destacado, títulos de canción o colección en negrita, artista y metadatos más pequeños y atenuados. Los nombres largos se truncan antes de empujar los controles.
- Espaciado regular, alineación a una misma columna y esquinas discretamente redondeadas. Las filas de canciones son densas; las portadas y el espacio entre secciones aportan la separación.
- Barra inferior persistente con Inicio, Buscar y Biblioteca. El minirreproductor queda inmediatamente encima de ella y muestra portada, canción, artista, favorito y play/pausa.
- Los degradados de color pertenecen a pantallas concretas: Inicio y «Tus me gusta» usan una cabecera morada que se funde con el negro; el reproductor usa el color dominante de la portada. En PabloStify, el rojo puede aparecer en acciones y detalles, pero no debe sustituir todas las fotografías ni borrar esos degradados.

## Mapa de pantallas y estados del PDF

| Páginas | Pantalla o estado observado | Patrón a aplicar en PabloStify |
|---|---|---|
| 23–25 | Biblioteca en lista, con elemento activo y distintas posiciones | Avatar + «Tu biblioteca» arriba; buscar y añadir a la derecha; chips de filtro; orden y cambio de vista; filas con portada a la izquierda, dos líneas de texto y estado activo; minirreproductor y navegación abajo. |
| 26 | «Tus me gusta» con búsqueda y orden | Cabecera en degradado morado, volver, título, número de canciones, botón principal circular y listado denso. |
| 27–31 | Marca, carga y base de Inicio | Fondo negro y marca aislada en carga; Inicio mantiene controles superiores y navegación inferior. |
| 32 | Inicio con contenido | Saludo arriba; mosaico compacto de accesos rápidos en dos columnas; lanzamiento destacado horizontal; carrusel de recomendaciones cuadradas; minirreproductor sobre navegación. |
| 33–36 | Buscar y exploración | Título, campo de búsqueda blanco de ancho casi completo; tarjetas de géneros en dos columnas con color propio, título arriba e imagen recortada en esquina inferior; desplazamiento vertical. |
| 37–40 | Biblioteca: lista, cuadrícula y filtros | Mismo encabezado y barra inferior en todos los estados. Chips seleccionados rellenos; cuadrícula de carátulas grandes; la selección de álbumes o playlists cambia el contenido central. |
| 41–44 | «Tus me gusta» en distintos desplazamientos | El degradado queda en la parte superior y la lista se desplaza; filas con portada pequeña, favorito y menú de opciones. |
| 45–46 | Menú de una canción | Superficie oscura a pantalla casi completa; portada y datos centrados arriba, acciones apiladas con icono y texto: favorito, playlist, cola, álbum y artista. |
| 47–51 | Reproductor completo y cambio de favorito | Cerrar arriba; origen de reproducción centrado; portada grande; título y artista debajo; corazón; progreso fino; controles de aleatorio, anterior, play/pausa grande, siguiente y repetir; acciones secundarias al pie. |
| 52–56 | Biblioteca filtrada y estados vacíos | Chip activo visible y opción de quitar filtro; las tarjetas mantienen el mismo patrón; los estados vacíos conservan encabezado, minirreproductor y navegación. |

## Componentes reutilizables para la implementación

La base visual de la tarea 2 está implementada en `PabloComponents.kt`. Los componentes que ya se usan en las pantallas son `PabloBrandHeader`, `PabloTopBar`, `PabloHeading`, `PabloSection`, `PabloFilterChip`, `PabloSongRow`, `PabloAlbumCard`, `PabloCollectionRow`, `PabloMiniPlayer`, `PabloBottomNav`, `PabloPlayButton` y `PabloEmptyState`. Las pantallas nuevas deben reutilizarlos antes de añadir variantes.

1. `PabloTopBar`: avatar/logo, título y hasta dos acciones. En páginas secundarias, flecha de retorno y título.
2. `FilterChip`: contorno fino cuando está inactivo; relleno rojo cuando está seleccionado. El tamaño se ajusta al texto.
3. `SongRow`: portada cuadrada pequeña, título, artista y, cuando corresponda, corazón y menú. La canción activa usa acento rojo en el título.
4. `CollectionCard`: portada cuadrada, título y subtítulo, con versión para lista y cuadrícula.
5. `GenreCard`: rectángulo de color propio, nombre arriba e imagen parcial en la esquina inferior derecha.
6. `MiniPlayer`: superficie oscura cálida, progreso fino y controles compactos; siempre sobre `BottomNav` cuando hay canción seleccionada.
7. `BottomNav`: tres destinos con iconos de trazo y etiquetas pequeñas; selección visible.
8. `PrimaryPlayButton`: círculo rojo con icono de reproducción oscuro; se utiliza en álbum, playlist y favoritos.
9. `PlayerScreen`: composición vertical de portada grande, metadatos, progreso y controles.
10. `SongActions`: portada y datos de la canción seguidos de acciones en una columna.

## Reglas para pantallas nuevas

- Álbum, artista y playlist deben reutilizar la cabecera, la portada grande, el conteo de canciones, `PrimaryPlayButton` y `SongRow`. El PDF no incluye un diseño completo de esas tres pantallas, por lo que esta es una extensión coherente del patrón de «Tus me gusta».
- Cola reutiliza `PabloTopBar` y `SongRow`. Las acciones de reordenar y quitar deben conservar el espaciado y los controles compactos del resto de la app.
- Importación, cuenta y ajustes reutilizan fondo oscuro, encabezado, campos y botones del mismo sistema visual. No deben introducir colores ni tarjetas que parezcan de otra aplicación.
- Las etiquetas de la interfaz provienen de recursos ES/EN. «PabloStify», portadas y nombres propios se mantienen como contenido.

## Diferencias observables que hay que corregir en la app actual

- Inicio perdió el mosaico de accesos rápidos y el lanzamiento horizontal del diseño; ahora muestra una lista más genérica.
- Buscar conserva la cuadrícula, pero usa categorías e imágenes del ejemplo en vez de datos o categorías coherentes con el catálogo de PabloStify.
- Biblioteca mezcla carruseles de álbum y artista con la lista sin la jerarquía compacta del Figma; los filtros y el orden necesitan volver a ocupar una banda clara bajo la cabecera.
- «Tus me gusta» usa un degradado rojo intenso; el diseño de referencia usa morado oscuro en la cabecera y negro en el cuerpo.
- El reproductor actual usa rojo degradado en toda la pantalla y carece de parte de la distribución de acciones inferiores del diseño.
- Playlists y cola funcionan, pero todavía se ven como pantallas Material genéricas. Deben adoptar `PabloTopBar`, `SongRow`, `CollectionCard` y el tratamiento de cabecera correspondiente.

## Criterio de aceptación visual

En el emulador, comparar Inicio (p. 32), Buscar (pp. 33–36), Biblioteca (pp. 37–40), Favoritos (pp. 41–44), menú de canción (pp. 45–46) y reproductor (pp. 47–51). Deben coincidir la jerarquía, posición relativa de secciones, densidad de filas, proporción de portadas, filtros, minirreproductor y barra inferior. Las diferencias intencionales son el nombre/logo PabloStify, el acento rojo y el contenido musical del usuario.
