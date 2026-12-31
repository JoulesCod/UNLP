### Taller de Lenguajes II — Facultad de Informática (UNLP)
# Trabajo Final Integrador — Entregable 3

Plataforma de streaming de audio con interfaz gráfica en Swing, organizada con el patrón MVC.

## Cómo ejecutarla

1. Abrir **esta carpeta** en VS Code (requiere Java 15 o superior). Los `.jar` de `lib/` se agregan solos.
2. Copiar los archivos de audio en la carpeta `audio/`. No están en el repositorio.
3. Ejecutar `src/App.java`.

La primera vez se crea `plataforma.db` con un catálogo de ejemplo. Los contenidos buscan estos archivos:

| Contenido | Archivo |
|---|---|
| RE LOCO | `audio/RE LOCO.mp3` |
| La Rompe 1 | `audio/La Rompe 1.mp3` |
| La Rompe 2 | `audio/La Rompe 2.mp3` |
| The Best Profe (base y voz sintéticas) | `audio/sebastian-villena.mp3` |
| Shadow Slave - Capítulo 1 | `audio/shadow-slave-capitulo-1.mp3` |
| Historias del puerto (narrado con voces sintéticas) | `audio/historias-del-puerto.mp3` |
| El faro apagado | Ninguno, para mostrar el aviso de archivo faltante |

Se admiten archivos MP3 y WAV. Si falta un archivo, la aplicación avisa y sigue funcionando.
Con el argumento `consola`, `App` abre el menú de texto del entregable 2.

## Dónde está cada tema

| Tema | Clases |
|---|---|
| Vistas Swing | `VentanaLoginRegistro`, `VentanaPrincipal`, `VentanaBusqueda`, `VentanaReproductor`, `PanelContenidos`; colores e íconos en `Estilo`, `Icono` y `Portada` |
| Excepciones | `RegistroUsuarioInvalidoException`, `BusquedaContenidoInvalidaException` |
| Entrada/salida | `GestorDeAudioFiles` (lectura del disco), `ReproductorAudio` (sonido), `DecodificadorMp3` (MP3, con la librería JLayer) |
| Concurrencia | `PublicidadController` (`Timer`), `VentanaReproductor` (`SwingWorker` para leer el audio) |

En la base de datos se guarda la ruta relativa de cada audio, no el archivo.
