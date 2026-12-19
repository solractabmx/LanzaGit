# Arquitectura inicial de LanzaGit

## Objetivo
Publicar conjuntos de archivos en GitHub conservando rutas relativas, con una experiencia equivalente en Android y web.

## Flujo de publicación
1. El usuario selecciona una carpeta, archivos o ZIP.
2. El cliente normaliza rutas relativas y muestra una vista previa.
3. Se aplican reglas de exclusión (.gitignore) y límites configurables.
4. El usuario selecciona repositorio y rama, y confirma posibles reemplazos.
5. El servidor valida la sesión y prepara blobs y un Git Tree.
6. Se crea un commit y se actualiza la referencia de la rama.
7. Se informa progreso, archivos omitidos y errores.

## Seguridad
- OAuth y secretos permanecen en servidor; no se incrusta Client Secret en Android ni navegador.
- Solicitar permisos mínimos de GitHub.
- Validar rutas para impedir traversal (por ejemplo, segmentos ..), nombres inválidos y archivos excesivos.
- No publicar nada sin confirmación explícita del usuario.
- Nunca registrar tokens ni contenido privado de archivos.

## Android
Proyecto Gradle en la raíz para que CodeAssist detecte `settings.gradle.kts`. Módulo `app`; selección de documentos/carpetas mediante Storage Access Framework.

## Web
Next.js dentro de `web/`; Vercel debe usar esa carpeta como Root Directory. La futura API OAuth y las operaciones GitHub se ejecutarán en rutas de servidor.

## Decisión para lotes
Usar Git Database API (blobs + trees + commits) para evitar un commit independiente por cada archivo y preservar la estructura completa del envío.
