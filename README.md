# Axiomsafio Menu (Fabric 1.21.1)

Reemplaza el menu principal y el de pausa de Minecraft:
- Menu principal: video de fondo + cabecera AXIOM STUDIO + logo AXIOMSAFIO 4 + JUGAR (entra a axiomsafio.mcsh.gg) / OPCIONES / SALIR.
- Pausa (ESC): VOLVER AL JUEGO / OPCIONES / DESCONECTARSE.
- Opciones (desde el menu principal): fondo con la imagen de AXIOMSAFIO.
- Pantalla de carga de Minecraft: fondo negro/gris con tu foto + AXIOM STUDIO + CARGANDO.

## Como generar el .jar con GitHub
1. Crea un repositorio nuevo en GitHub.
2. Sube el contenido de esta carpeta. OJO: el navegador NO sube la carpeta oculta `.github`.
   Crea ese archivo a mano: "Add file" -> "Create new file" -> nombre `.github/workflows/build.yml`
   y pega el contenido del archivo `build.yml.txt` de esta carpeta.
3. Pestana **Actions** -> se ejecuta "Build mod" (2-4 min). Si no arranca: "Run workflow".
4. Al terminar en verde, abajo en **Artifacts** descarga `axiom-menu` (dentro esta el .jar).
5. Ponlo en la carpeta `mods` (Minecraft 1.21.1, Fabric Loader 0.16+).

## Cambiar cosas
- IP del boton JUGAR: `src/main/java/com/hexasafio/HexaTitleScreen.java` (`SERVER_IP`).
- Imagenes: `src/main/resources/assets/hexasafio/textures/gui/` y `options_bg.jpg`.
- Video: `assets/hexasafio/video/frames.bin`.
- Pantalla de carga: `assets/hexasafio/splash/` (bg.jpg, logo.png, cargando.png).
